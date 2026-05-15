package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.PdbIterator;
import pl.seiftnesse.pdb.common.ParseBuffer;

public final class DebugSubsectionIterator implements PdbIterator<DebugSubsection> {

    private final ParseBuffer buf;

    public DebugSubsectionIterator(byte[] data) {
        this.buf = new ParseBuffer(data);
    }

    public DebugSubsectionIterator(byte[] data, int offset, int length) {
        this.buf = new ParseBuffer(data, offset, length);
    }

    @Override
    public DebugSubsection next() throws PdbException {
        while (!buf.isEmpty()) {
            int rawKind = buf.parseU32();
            int len = buf.parseU32();
            int dataOffset = buf.takeOffset(len);
            DebugSubsectionKind kind = DebugSubsectionKind.parse(rawKind);
            if (kind == null) continue;
            return new DebugSubsection(kind, buf.backingData(), dataOffset, len);
        }
        return null;
    }
}
