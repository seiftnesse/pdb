package pl.seiftnesse.pdb.msf;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.source.Source;
import pl.seiftnesse.pdb.source.SourceView;

import java.io.IOException;

public final class BigMsf implements Msf {

    static final byte[] MAGIC = {
            'M', 'i', 'c', 'r', 'o', 's', 'o', 'f', 't', ' ',
            'C', '/', 'C', '+', '+', ' ', 'M', 'S', 'F', ' ',
            '7', '.', '0', '0', '\r', '\n', 0x1a, 'D', 'S', 0, 0, 0
    };

    private final Source source;
    private final int pageSize;
    private final int maxValidPage;

    private enum StreamTableState { HEADER_ONLY, TABLE_FOUND, AVAILABLE }

    private StreamTableState state;
    private int streamTableSizeBytes;
    private PageList streamTableLocationLocation;
    private PageList streamTableLocation;
    private SourceView streamTableView;

    private BigMsf(Source source, int pageSize, int maxValidPage,
                   int streamTableSizeBytes, PageList streamTableLocationLocation) {
        this.source = source;
        this.pageSize = pageSize;
        this.maxValidPage = maxValidPage;
        this.streamTableSizeBytes = streamTableSizeBytes;
        this.streamTableLocationLocation = streamTableLocationLocation;
        this.state = StreamTableState.HEADER_ONLY;
    }

    static BigMsf parse(Source source, SourceView headerView) throws PdbException {
        ParseBuffer buf = new ParseBuffer(headerView.asBytes());

        byte[] magic = buf.take(32);
        for (int i = 0; i < MAGIC.length; i++) {
            if (magic[i] != MAGIC[i]) {
                throw PdbException.of(PdbException.Kind.UNRECOGNIZED_FILE_FORMAT, "Not a Big MSF file");
            }
        }

        int pageSize = buf.parseU32();
        buf.parseU32();
        int pagesUsed = buf.parseU32();
        int directorySize = buf.parseU32();
        buf.parseU32();

        if (Integer.bitCount(pageSize) != 1 || pageSize < 0x100 || pageSize > 128 * 0x10000) {
            throw PdbException.invalidPageSize(pageSize);
        }

        int sizeOfStreamTableInPages = pagesNeededToStore(directorySize, pageSize);
        int sizeOfStreamTablePageListInPages = pagesNeededToStore(sizeOfStreamTableInPages * 4, pageSize);

        PageList streamTableLocLoc = new PageList(pageSize);
        for (int i = 0; i < sizeOfStreamTablePageListInPages; i++) {
            int p = buf.parseU32();
            streamTableLocLoc.push(validatePage(p, pagesUsed));
        }
        streamTableLocLoc.truncate(sizeOfStreamTableInPages * 4);

        return new BigMsf(source, pageSize, pagesUsed, directorySize, streamTableLocLoc);
    }

    private static int pagesNeededToStore(int bytes, int pageSize) {
        return (bytes + (pageSize - 1)) / pageSize;
    }

    private static int validatePage(int page, int maxValid) throws PdbException {
        if (page == 0 || Integer.compareUnsigned(page, maxValid) > 0) {
            throw PdbException.pageOutOfRange(page);
        }
        return page;
    }

    private SourceView view(PageList list) throws PdbException {
        try {
            SourceView v = source.view(list.sourceSlices());
            if (v.length() != list.totalBytes()) {
                throw new IllegalStateException("Source returned wrong size");
            }
            return v;
        } catch (IOException e) {
            throw PdbException.io(e);
        }
    }

    private void findStreamTable() throws PdbException {
        if (state != StreamTableState.HEADER_ONLY) return;

        SourceView locationView = view(streamTableLocationLocation);
        PageList pageList = new PageList(pageSize);
        ParseBuffer buf = new ParseBuffer(locationView.asBytes());
        while (!buf.isEmpty()) {
            int p = buf.parseU32();
            pageList.push(validatePage(p, maxValidPage));
        }
        pageList.truncate(streamTableSizeBytes);
        this.streamTableLocation = pageList;
        this.state = StreamTableState.TABLE_FOUND;
    }

    private void makeStreamTableAvailable() throws PdbException {
        if (state == StreamTableState.HEADER_ONLY) {
            findStreamTable();
        }
        if (state == StreamTableState.TABLE_FOUND) {
            this.streamTableView = view(streamTableLocation);
            this.state = StreamTableState.AVAILABLE;
        }
    }

    private PageList lookupStream(int streamNumber) throws PdbException {
        makeStreamTableAvailable();
        ParseBuffer table = new ParseBuffer(streamTableView.asBytes());
        int streamCount = table.parseU32();

        if (Integer.compareUnsigned(streamNumber, streamCount) >= 0) {
            throw PdbException.streamNotFound(streamNumber);
        }

        int pagesToSkip = 0;
        for (int i = 0; i < streamNumber; i++) {
            int bytes = table.parseU32();
            if (bytes != 0xFFFF_FFFF) {
                pagesToSkip += pagesNeededToStore(bytes, pageSize);
            }
        }

        int bytesInStream = table.parseU32();
        if (bytesInStream == 0xFFFF_FFFF) {
            throw PdbException.streamNotFound(streamNumber);
        }
        int pagesInStream = pagesNeededToStore(bytesInStream, pageSize);

        table.take((streamCount - streamNumber - 1) * 4);
        table.take(pagesToSkip * 4);

        PageList list = new PageList(pageSize);
        for (int i = 0; i < pagesInStream; i++) {
            int p = table.parseU32();
            list.push(validatePage(p, maxValidPage));
        }
        list.truncate(bytesInStream);
        return list;
    }

    @Override
    public Stream get(int streamNumber, Integer limit) throws PdbException {
        PageList list = lookupStream(streamNumber);
        if (limit != null) {
            list.truncate(limit);
        }
        return new Stream(view(list));
    }
}
