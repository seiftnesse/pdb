package pl.seiftnesse.pdb.symbol;

public enum SourceLanguage {
    C(0x00),
    CPP(0x01),
    FORTRAN(0x02),
    MASM(0x03),
    PASCAL(0x04),
    BASIC(0x05),
    COBOL(0x06),
    LINK(0x07),
    CVTRES(0x08),
    CVTPGD(0x09),
    CSHARP(0x0a),
    VB(0x0b),
    IL_ASM(0x0c),
    JAVA(0x0d),
    JSCRIPT(0x0e),
    MSIL(0x0f),
    HLSL(0x10),
    D(0x44);

    private final int value;

    SourceLanguage(int value) {
        this.value = value;
    }

    public int value() {
        return value;
    }

    public static SourceLanguage fromRaw(int v) {
        for (SourceLanguage l : values()) {
            if (l.value == v) return l;
        }
        return MASM;
    }
}
