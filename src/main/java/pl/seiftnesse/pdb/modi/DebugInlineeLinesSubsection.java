package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.PdbIterator;
import pl.seiftnesse.pdb.common.FileIndex;
import pl.seiftnesse.pdb.common.IdIndex;
import pl.seiftnesse.pdb.common.ParseBuffer;

final class DebugInlineeLinesSubsection {

    private final boolean hasExtraFiles;
    private final byte[] data;
    private final int offset;
    private final int length;

    static final DebugInlineeLinesSubsection EMPTY = new DebugInlineeLinesSubsection(false, new byte[0], 0, 0);

    private DebugInlineeLinesSubsection(boolean hasExtraFiles, byte[] data, int offset, int length) {
        this.hasExtraFiles = hasExtraFiles;
        this.data = data;
        this.offset = offset;
        this.length = length;
    }

    static DebugInlineeLinesSubsection parse(byte[] data, int offset, int length) throws PdbException {
        ParseBuffer buf = new ParseBuffer(data, offset, length);
        int signature = buf.parseU32();
        boolean hasExtra = signature == ModiConstants.CV_INLINEE_SOURCE_LINE_SIGNATURE_EX;
        int dataOffset = buf.position() + offset;
        int dataLen = length - buf.position();
        return new DebugInlineeLinesSubsection(hasExtra, data, dataOffset, dataLen);
    }

    PdbIterator<InlineeSourceLine> lines() {
        return new InlineeLineParseIter(new ParseBuffer(data, offset, length), hasExtraFiles);
    }

    private static final class InlineeLineParseIter implements PdbIterator<InlineeSourceLine> {

        private final ParseBuffer buf;
        private final boolean hasExtra;

        InlineeLineParseIter(ParseBuffer buf, boolean hasExtra) {
            this.buf = buf;
            this.hasExtra = hasExtra;
        }

        @Override
        public InlineeSourceLine next() throws PdbException {
            if (buf.isEmpty()) return null;
            IdIndex inlinee = new IdIndex(buf.parseU32());
            FileIndex fileId = new FileIndex(buf.parseU32());
            int line = buf.parseU32();
            byte[] extra = new byte[0];
            if (hasExtra) {
                int count = buf.parseU32();
                extra = buf.take(count * 4);
            }
            return new InlineeSourceLine(inlinee, fileId, line, extra);
        }
    }
}
