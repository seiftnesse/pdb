package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.PdbException;

public enum DebugSubsectionKind {
    SYMBOLS(0xf1),
    LINES(0xf2),
    STRING_TABLE(0xf3),
    FILE_CHECKSUMS(0xf4),
    FRAME_DATA(0xf5),
    INLINEE_LINES(0xf6),
    CROSS_SCOPE_IMPORTS(0xf7),
    CROSS_SCOPE_EXPORTS(0xf8),
    IL_LINES(0xf9),
    FUNC_MD_TOKEN_MAP(0xfa),
    TYPE_MD_TOKEN_MAP(0xfb),
    MERGED_ASSEMBLY_INPUT(0xfc),
    COFF_SYMBOL_RVA(0xfd);

    private final int value;

    DebugSubsectionKind(int value) {
        this.value = value;
    }

    public int value() {
        return value;
    }

    public static DebugSubsectionKind parse(int value) throws PdbException {
        if (value == ModiConstants.DEBUG_S_IGNORE) return null;
        for (DebugSubsectionKind k : values()) {
            if (k.value == value) return k;
        }
        throw PdbException.unimplementedDebugSubsection(value);
    }
}
