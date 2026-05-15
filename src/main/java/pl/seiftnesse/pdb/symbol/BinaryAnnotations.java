package pl.seiftnesse.pdb.symbol;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.PdbIterator;
import pl.seiftnesse.pdb.common.FileIndex;
import pl.seiftnesse.pdb.common.ParseBuffer;

public final class BinaryAnnotations {

    private final byte[] data;
    private final int offset;
    private final int length;

    public BinaryAnnotations(byte[] data, int offset, int length) {
        this.data = data;
        this.offset = offset;
        this.length = length;
    }

    public PdbIterator<BinaryAnnotation> iter() {
        return new Iter(new ParseBuffer(data, offset, length));
    }

    private static final class Iter implements PdbIterator<BinaryAnnotation> {

        private ParseBuffer buf;
        private boolean done = false;

        Iter(ParseBuffer buf) {
            this.buf = buf;
        }

        private int uncompressNext() throws PdbException {
            int b1 = buf.parseU8();
            if ((b1 & 0x80) == 0) return b1;
            int b2 = buf.parseU8();
            if ((b1 & 0xC0) == 0x80) {
                return ((b1 & 0x3F) << 8) | b2;
            }
            int b3 = buf.parseU8();
            int b4 = buf.parseU8();
            if ((b1 & 0xE0) == 0xC0) {
                return ((b1 & 0x1F) << 24) | (b2 << 16) | (b3 << 8) | b4;
            }
            throw PdbException.invalidCompressedAnnotation();
        }

        private static int decodeSigned(int value) {
            if ((value & 1) != 0) {
                return -(value >> 1);
            }
            return value >> 1;
        }

        @Override
        public BinaryAnnotation next() throws PdbException {
            if (done || buf.isEmpty()) return null;
            int op = uncompressNext();
            return switch (op) {
                case 0 -> {
                    done = true;
                    yield null;
                }
                case 1 -> new BinaryAnnotation.CodeOffset(uncompressNext());
                case 2 -> new BinaryAnnotation.ChangeCodeOffsetBase(uncompressNext());
                case 3 -> new BinaryAnnotation.ChangeCodeOffset(uncompressNext());
                case 4 -> new BinaryAnnotation.ChangeCodeLength(uncompressNext());
                case 5 -> new BinaryAnnotation.ChangeFile(new FileIndex(uncompressNext()));
                case 6 -> new BinaryAnnotation.ChangeLineOffset(decodeSigned(uncompressNext()));
                case 7 -> new BinaryAnnotation.ChangeLineEndDelta(uncompressNext());
                case 8 -> new BinaryAnnotation.ChangeRangeKind(uncompressNext());
                case 9 -> new BinaryAnnotation.ChangeColumnStart(uncompressNext());
                case 10 -> new BinaryAnnotation.ChangeColumnEndDelta(decodeSigned(uncompressNext()));
                case 11 -> {
                    int operand = uncompressNext();
                    yield new BinaryAnnotation.ChangeCodeOffsetAndLineOffset(operand & 0xF, decodeSigned(operand >> 4));
                }
                case 12 -> new BinaryAnnotation.ChangeCodeLengthAndCodeOffset(uncompressNext(), uncompressNext());
                case 13 -> new BinaryAnnotation.ChangeColumnEnd(uncompressNext());
                default -> throw PdbException.unknownBinaryAnnotation(op);
            };
        }
    }
}
