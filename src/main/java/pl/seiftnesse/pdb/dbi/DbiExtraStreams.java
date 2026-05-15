package pl.seiftnesse.pdb.dbi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.StreamIndex;

public record DbiExtraStreams(
        StreamIndex fpo,
        StreamIndex exception,
        StreamIndex fixup,
        StreamIndex omapToSrc,
        StreamIndex omapFromSrc,
        StreamIndex sectionHeaders,
        StreamIndex tokenRidMap,
        StreamIndex xdata,
        StreamIndex pdata,
        StreamIndex framedata,
        StreamIndex originalSectionHeaders
) {

    public static DbiExtraStreams parse(ParseBuffer buf) throws PdbException {
        if (buf.length() % 2 != 0) {
            throw PdbException.invalidStreamLength("DbgDataHdr");
        }
        return new DbiExtraStreams(
                nextIndex(buf), nextIndex(buf), nextIndex(buf), nextIndex(buf),
                nextIndex(buf), nextIndex(buf), nextIndex(buf), nextIndex(buf),
                nextIndex(buf), nextIndex(buf), nextIndex(buf));
    }

    public static DbiExtraStreams fromDebugInformation(DebugInformation di) throws PdbException {
        DbiHeader header = di.header();
        int offset = di.headerLen()
                + header.moduleListSize()
                + header.sectionContributionSize()
                + header.sectionMapSize()
                + header.fileInfoSize()
                + header.typeServerMapSize()
                + header.ecSubstreamSize();
        ParseBuffer buf = di.streamBuffer();
        buf.take(offset);
        ParseBuffer extra = buf.subView(header.debugHeaderSize());
        return parse(extra);
    }

    private static StreamIndex nextIndex(ParseBuffer buf) throws PdbException {
        if (buf.isEmpty()) return StreamIndex.none();
        return new StreamIndex(buf.parseU16());
    }
}
