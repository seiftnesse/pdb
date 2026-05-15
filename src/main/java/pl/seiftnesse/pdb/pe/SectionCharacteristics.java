package pl.seiftnesse.pdb.pe;

public record SectionCharacteristics(int value) {

    public static final int IMAGE_SCN_TYPE_NO_PAD = 0x00000008;
    public static final int IMAGE_SCN_CNT_CODE = 0x00000020;
    public static final int IMAGE_SCN_CNT_INITIALIZED_DATA = 0x00000040;
    public static final int IMAGE_SCN_CNT_UNINITIALIZED_DATA = 0x00000080;
    public static final int IMAGE_SCN_LNK_OTHER = 0x00000100;
    public static final int IMAGE_SCN_LNK_INFO = 0x00000200;
    public static final int IMAGE_SCN_LNK_REMOVE = 0x00000800;
    public static final int IMAGE_SCN_LNK_COMDAT = 0x00001000;
    public static final int IMAGE_SCN_NO_DEFER_SPEC_EXC = 0x00004000;
    public static final int IMAGE_SCN_GPREL = 0x00008000;
    public static final int IMAGE_SCN_MEM_PURGEABLE = 0x00020000;
    public static final int IMAGE_SCN_MEM_LOCKED = 0x00040000;
    public static final int IMAGE_SCN_MEM_PRELOAD = 0x00080000;
    public static final int IMAGE_SCN_ALIGN_1BYTES = 0x00100000;
    public static final int IMAGE_SCN_ALIGN_2BYTES = 0x00200000;
    public static final int IMAGE_SCN_ALIGN_4BYTES = 0x00300000;
    public static final int IMAGE_SCN_ALIGN_8BYTES = 0x00400000;
    public static final int IMAGE_SCN_ALIGN_16BYTES = 0x00500000;
    public static final int IMAGE_SCN_ALIGN_32BYTES = 0x00600000;
    public static final int IMAGE_SCN_ALIGN_64BYTES = 0x00700000;
    public static final int IMAGE_SCN_ALIGN_128BYTES = 0x00800000;
    public static final int IMAGE_SCN_ALIGN_256BYTES = 0x00900000;
    public static final int IMAGE_SCN_ALIGN_512BYTES = 0x00A00000;
    public static final int IMAGE_SCN_ALIGN_1024BYTES = 0x00B00000;
    public static final int IMAGE_SCN_ALIGN_2048BYTES = 0x00C00000;
    public static final int IMAGE_SCN_ALIGN_4096BYTES = 0x00D00000;
    public static final int IMAGE_SCN_ALIGN_8192BYTES = 0x00E00000;
    public static final int IMAGE_SCN_LNK_NRELOC_OVFL = 0x01000000;
    public static final int IMAGE_SCN_MEM_DISCARDABLE = 0x02000000;
    public static final int IMAGE_SCN_MEM_NOT_CACHED = 0x04000000;
    public static final int IMAGE_SCN_MEM_NOT_PAGED = 0x08000000;
    public static final int IMAGE_SCN_MEM_SHARED = 0x10000000;
    public static final int IMAGE_SCN_MEM_EXECUTE = 0x20000000;
    public static final int IMAGE_SCN_MEM_READ = 0x40000000;
    public static final int IMAGE_SCN_MEM_WRITE = 0x80000000;

    public boolean executable() { return (value & IMAGE_SCN_CNT_CODE) != 0; }
    public boolean initializedData() { return (value & IMAGE_SCN_CNT_INITIALIZED_DATA) != 0; }
    public boolean uninitializedData() { return (value & IMAGE_SCN_CNT_UNINITIALIZED_DATA) != 0; }
    public boolean other() { return (value & IMAGE_SCN_LNK_OTHER) != 0; }
    public boolean info() { return (value & IMAGE_SCN_LNK_INFO) != 0; }
    public boolean remove() { return (value & IMAGE_SCN_LNK_REMOVE) != 0; }
    public boolean comdat() { return (value & IMAGE_SCN_LNK_COMDAT) != 0; }
    public boolean deferSpeculativeExceptions() { return (value & IMAGE_SCN_NO_DEFER_SPEC_EXC) != 0; }
    public boolean globalPointerRelative() { return (value & IMAGE_SCN_GPREL) != 0; }
    public boolean purgeable() { return (value & IMAGE_SCN_MEM_PURGEABLE) != 0; }
    public boolean locked() { return (value & IMAGE_SCN_MEM_LOCKED) != 0; }
    public boolean preload() { return (value & IMAGE_SCN_MEM_PRELOAD) != 0; }
    public boolean lnkNrelocOvfl() { return (value & IMAGE_SCN_LNK_NRELOC_OVFL) != 0; }
    public boolean discardable() { return (value & IMAGE_SCN_MEM_DISCARDABLE) != 0; }
    public boolean notCached() { return (value & IMAGE_SCN_MEM_NOT_CACHED) != 0; }
    public boolean notPaged() { return (value & IMAGE_SCN_MEM_NOT_PAGED) != 0; }
    public boolean shared() { return (value & IMAGE_SCN_MEM_SHARED) != 0; }
    public boolean execute() { return (value & IMAGE_SCN_MEM_EXECUTE) != 0; }
    public boolean read() { return (value & IMAGE_SCN_MEM_READ) != 0; }
    public boolean write() { return (value & IMAGE_SCN_MEM_WRITE) != 0; }

    public Integer alignment() {
        return switch (value & 0x00F00008) {
            case IMAGE_SCN_ALIGN_1BYTES -> 1;
            case IMAGE_SCN_ALIGN_2BYTES -> 2;
            case IMAGE_SCN_ALIGN_4BYTES -> 4;
            case IMAGE_SCN_ALIGN_8BYTES -> 8;
            case IMAGE_SCN_ALIGN_16BYTES -> 16;
            case IMAGE_SCN_ALIGN_32BYTES -> 32;
            case IMAGE_SCN_ALIGN_64BYTES -> 64;
            case IMAGE_SCN_ALIGN_128BYTES -> 128;
            case IMAGE_SCN_ALIGN_256BYTES -> 256;
            case IMAGE_SCN_ALIGN_512BYTES -> 512;
            case IMAGE_SCN_ALIGN_1024BYTES -> 1024;
            case IMAGE_SCN_ALIGN_2048BYTES -> 2048;
            case IMAGE_SCN_ALIGN_4096BYTES -> 4096;
            case IMAGE_SCN_ALIGN_8192BYTES -> 8192;
            case IMAGE_SCN_TYPE_NO_PAD -> 1;
            default -> null;
        };
    }
}
