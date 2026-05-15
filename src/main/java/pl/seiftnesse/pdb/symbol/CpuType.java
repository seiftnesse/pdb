package pl.seiftnesse.pdb.symbol;

public enum CpuType {
    INTEL_8080(0x0),
    INTEL_8086(0x1),
    INTEL_80286(0x2),
    INTEL_80386(0x3),
    INTEL_80486(0x4),
    PENTIUM(0x5),
    PENTIUM_PRO(0x6),
    PENTIUM_3(0x7),
    MIPS(0x10),
    MIPS16(0x11),
    MIPS32(0x12),
    MIPS64(0x13),
    MIPS_I(0x14),
    MIPS_II(0x15),
    MIPS_III(0x16),
    MIPS_IV(0x17),
    MIPS_V(0x18),
    M68000(0x20),
    M68010(0x21),
    M68020(0x22),
    M68030(0x23),
    M68040(0x24),
    ALPHA(0x30),
    ALPHA_21164(0x31),
    ALPHA_21164A(0x32),
    ALPHA_21264(0x33),
    ALPHA_21364(0x34),
    PPC601(0x40),
    PPC603(0x41),
    PPC604(0x42),
    PPC620(0x43),
    PPCFP(0x44),
    PPCBE(0x45),
    SH3(0x50),
    SH3E(0x51),
    SH3_DSP(0x52),
    SH4(0x53),
    SH_MEDIA(0x54),
    ARM3(0x60),
    ARM4(0x61),
    ARM4T(0x62),
    ARM5(0x63),
    ARM5T(0x64),
    ARM6(0x65),
    ARM_XMAC(0x66),
    ARM_WMMX(0x67),
    ARM7(0x68),
    ARM64(0x69),
    OMNI(0x70),
    IA64(0x80),
    IA64_2(0x81),
    CEE(0x90),
    AM33(0xa0),
    M32R(0xb0),
    TRI_CORE(0xc0),
    X64(0xd0),
    EBC(0xe0),
    THUMB(0xf0),
    ARMNT(0xf4),
    D3D11_SHADER(0x100);

    private final int value;

    CpuType(int value) {
        this.value = value;
    }

    public int value() {
        return value;
    }

    public static CpuType fromRaw(int v) {
        for (CpuType c : values()) {
            if (c.value == v) return c;
        }
        return INTEL_8080;
    }
}
