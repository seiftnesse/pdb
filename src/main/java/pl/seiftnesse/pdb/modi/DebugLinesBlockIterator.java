package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.PdbIterator;
import pl.seiftnesse.pdb.common.ParseBuffer;

final class DebugLinesBlockIterator implements PdbIterator<DebugLinesBlock> {

    final DebugLinesHeader sectionHeader;
    private final ParseBuffer buf;

    static final DebugLinesBlockIterator EMPTY = new DebugLinesBlockIterator(null, new ParseBuffer(new byte[0]));

    DebugLinesBlockIterator(DebugLinesHeader sectionHeader, ParseBuffer buf) {
        this.sectionHeader = sectionHeader;
        this.buf = buf;
    }

    @Override
    public DebugLinesBlock next() throws PdbException {
        if (buf.isEmpty()) return null;
        int fileIndex = buf.parseU32();
        int numLines = buf.parseU32();
        int blockSize = buf.parseU32();
        DebugLinesBlockHeader header = new DebugLinesBlockHeader(fileIndex, numLines, blockSize);
        int lineSize = header.lineSize();
        int columnSize = header.columnSize(sectionHeader);
        int lineDataOffset = buf.takeOffset(lineSize);
        int columnDataOffset = buf.takeOffset(columnSize);
        int remainder = header.dataSize() - lineSize - columnSize;
        if (remainder > 0) {
            buf.take(remainder);
        }
        return new DebugLinesBlock(header, buf.backingData(),
                lineDataOffset, lineSize,
                columnDataOffset, columnSize);
    }
}
