package pl.seiftnesse.pdb.dbi;

public enum MachineType {
    UNKNOWN(0x0),
    AM33(0x13),
    AMD64(0x8664),
    ARM(0x1C0),
    ARM64(0xAA64),
    ARM_NT(0x1C4),
    EBC(0xEBC),
    X86(0x14C),
    IA64(0x200),
    M32R(0x9041),
    MIPS16(0x266),
    MIPS_FPU(0x366),
    MIPS_FPU16(0x466),
    POWER_PC(0x1F0),
    POWER_PC_FP(0x1F1),
    R4000(0x166),
    RISC_V32(0x5032),
    RISC_V64(0x5064),
    RISC_V128(0x5128),
    SH3(0x1A2),
    SH3_DSP(0x1A3),
    SH4(0x1A6),
    SH5(0x1A8),
    THUMB(0x1C2),
    WCE_MIPS_V2(0x169),
    INVALID(0xFFFF);

    private final int value;

    MachineType(int value) {
        this.value = value;
    }

    public int value() {
        return value;
    }

    public static MachineType fromRaw(int v) {
        for (MachineType m : values()) {
            if (m.value == v) return m;
        }
        return UNKNOWN;
    }
}
