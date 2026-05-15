package pl.seiftnesse.pdb.tpi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.TypeIndex;

public record PrimitiveType(PrimitiveKind kind, Indirection indirection) implements TypeData {

    public static PrimitiveType ofIndex(TypeIndex index) throws PdbException {
        int raw = index.value();
        if (raw >= 0x1000) {
            throw new IllegalStateException("not a primitive type");
        }
        Indirection ind = switch (raw & 0xF00) {
            case 0x000 -> null;
            case 0x100 -> Indirection.NEAR16;
            case 0x200 -> Indirection.FAR16;
            case 0x300 -> Indirection.HUGE16;
            case 0x400 -> Indirection.NEAR32;
            case 0x500 -> Indirection.FAR32;
            case 0x600 -> Indirection.NEAR64;
            case 0x700 -> Indirection.NEAR128;
            default -> throw PdbException.typeNotFound(raw);
        };
        PrimitiveKind kind = switch (raw & 0xFF) {
            case 0x00 -> PrimitiveKind.NO_TYPE;
            case 0x03 -> PrimitiveKind.VOID;
            case 0x08 -> PrimitiveKind.HRESULT;
            case 0x10 -> PrimitiveKind.CHAR;
            case 0x20 -> PrimitiveKind.U_CHAR;
            case 0x68 -> PrimitiveKind.I8;
            case 0x69 -> PrimitiveKind.U8;
            case 0x70 -> PrimitiveKind.R_CHAR;
            case 0x71 -> PrimitiveKind.W_CHAR;
            case 0x7a -> PrimitiveKind.R_CHAR16;
            case 0x7b -> PrimitiveKind.R_CHAR32;
            case 0x11 -> PrimitiveKind.SHORT;
            case 0x21 -> PrimitiveKind.U_SHORT;
            case 0x72 -> PrimitiveKind.I16;
            case 0x73 -> PrimitiveKind.U16;
            case 0x12 -> PrimitiveKind.LONG;
            case 0x22 -> PrimitiveKind.U_LONG;
            case 0x74 -> PrimitiveKind.I32;
            case 0x75 -> PrimitiveKind.U32;
            case 0x13 -> PrimitiveKind.QUAD;
            case 0x23 -> PrimitiveKind.U_QUAD;
            case 0x76 -> PrimitiveKind.I64;
            case 0x77 -> PrimitiveKind.U64;
            case 0x14 -> PrimitiveKind.OCTA;
            case 0x24 -> PrimitiveKind.U_OCTA;
            case 0x78 -> PrimitiveKind.I128;
            case 0x79 -> PrimitiveKind.U128;
            case 0x46 -> PrimitiveKind.F16;
            case 0x40 -> PrimitiveKind.F32;
            case 0x45 -> PrimitiveKind.F32PP;
            case 0x44 -> PrimitiveKind.F48;
            case 0x41 -> PrimitiveKind.F64;
            case 0x42 -> PrimitiveKind.F80;
            case 0x43 -> PrimitiveKind.F128;
            case 0x50 -> PrimitiveKind.COMPLEX32;
            case 0x51 -> PrimitiveKind.COMPLEX64;
            case 0x52 -> PrimitiveKind.COMPLEX80;
            case 0x53 -> PrimitiveKind.COMPLEX128;
            case 0x30 -> PrimitiveKind.BOOL8;
            case 0x31 -> PrimitiveKind.BOOL16;
            case 0x32 -> PrimitiveKind.BOOL32;
            case 0x33 -> PrimitiveKind.BOOL64;
            default -> throw PdbException.typeNotFound(raw);
        };
        return new PrimitiveType(kind, ind);
    }
}
