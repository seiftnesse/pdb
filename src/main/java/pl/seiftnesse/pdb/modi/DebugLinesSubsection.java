package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;

final class DebugLinesSubsection {

    final DebugLinesHeader header;
    private final byte[] data;
    private final int offset;
    private final int length;

    private DebugLinesSubsection(DebugLinesHeader header, byte[] data, int offset, int length) {
        this.header = header;
        this.data = data;
        this.offset = offset;
        this.length = length;
    }

    static DebugLinesSubsection parse(byte[] data, int offset, int length) throws PdbException {
        ParseBuffer buf = new ParseBuffer(data, offset, length);
        int sectionOffset = buf.parseU32();
        int section = buf.parseU16();
        int flags = buf.parseU16();
        int codeSize = buf.parseU32();
        DebugLinesHeader header = new DebugLinesHeader(
                new PdbInternalSectionOffset(section, sectionOffset), flags, codeSize);
        int headerSize = 12;
        return new DebugLinesSubsection(header, data, offset + headerSize, length - headerSize);
    }

    DebugLinesBlockIterator blocks() {
        return new DebugLinesBlockIterator(header, new ParseBuffer(data, offset, length));
    }
}
