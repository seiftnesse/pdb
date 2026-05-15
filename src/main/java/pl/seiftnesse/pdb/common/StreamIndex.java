package pl.seiftnesse.pdb.common;

public record StreamIndex(int value) {

    public static final int NONE_VALUE = 0xFFFF;

    public StreamIndex {
        value &= 0xFFFF;
    }

    public static StreamIndex none() {
        return new StreamIndex(NONE_VALUE);
    }

    public boolean isSome() {
        return value != NONE_VALUE;
    }

    public boolean isNone() {
        return value == NONE_VALUE;
    }

    public Integer msfNumber() {
        return value == NONE_VALUE ? null : value;
    }
}
