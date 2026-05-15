package pl.seiftnesse.pdb.framedata;

public enum FrameType {
    UNKNOWN(0xFF),
    FPO(0),
    TRAP(1),
    TSS(2),
    STANDARD(3),
    FRAME_DATA(4);

    private final int value;

    FrameType(int value) {
        this.value = value;
    }

    public int value() {
        return value;
    }

    public static FrameType fromRaw(int v) {
        return switch (v) {
            case 0x00 -> FPO;
            case 0x01 -> TRAP;
            case 0x02 -> TSS;
            case 0x03 -> STANDARD;
            case 0x04 -> FRAME_DATA;
            default -> UNKNOWN;
        };
    }
}
