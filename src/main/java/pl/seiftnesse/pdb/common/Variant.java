package pl.seiftnesse.pdb.common;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.tpi.Constants;

public sealed interface Variant {

    record U8(int value) implements Variant {}
    record U16(int value) implements Variant {}
    record U32(long value) implements Variant {}
    record U64(long value) implements Variant {}
    record I8(int value) implements Variant {}
    record I16(short value) implements Variant {}
    record I32(int value) implements Variant {}
    record I64(long value) implements Variant {}

    static Variant parse(ParseBuffer buf) throws PdbException {
        int leaf = buf.parseU16();
        if (leaf < Constants.LF_NUMERIC) {
            return new U16(leaf);
        }
        return switch (leaf) {
            case Constants.LF_CHAR -> new U8(buf.parseU8());
            case Constants.LF_SHORT -> new I16(buf.parseI16());
            case Constants.LF_LONG -> new I32(buf.parseI32());
            case Constants.LF_QUADWORD -> new I64(buf.parseI64());
            case Constants.LF_USHORT -> new U16(buf.parseU16());
            case Constants.LF_ULONG -> new U32(buf.parseU32AsLong());
            case Constants.LF_UQUADWORD -> new U64(buf.parseU64());
            default -> throw PdbException.unexpectedNumericPrefix(leaf);
        };
    }
}
