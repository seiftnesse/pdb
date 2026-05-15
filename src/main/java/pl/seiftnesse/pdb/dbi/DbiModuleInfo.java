package pl.seiftnesse.pdb.dbi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.StreamIndex;

public record DbiModuleInfo(
        int opened,
        DbiSectionContribution section,
        int flags,
        StreamIndex stream,
        int symbolsSize,
        int linesSize,
        int c13LinesSize,
        int files,
        int filenameOffsets,
        int source,
        int compiler
) {

    public static DbiModuleInfo parse(ParseBuffer buf) throws PdbException {
        int opened = buf.parseU32();
        DbiSectionContribution sc = DbiSectionContribution.parse(buf);
        int flags = buf.parseU16();
        StreamIndex stream = new StreamIndex(buf.parseU16());
        int symbolsSize = buf.parseU32();
        int linesSize = buf.parseU32();
        int c13LinesSize = buf.parseU32();
        int files = buf.parseU16();
        buf.parseU16();
        int filenameOffsets = buf.parseU32();
        int source = buf.parseU32();
        int compiler = buf.parseU32();
        return new DbiModuleInfo(opened, sc, flags, stream, symbolsSize, linesSize, c13LinesSize,
                files, filenameOffsets, source, compiler);
    }
}
