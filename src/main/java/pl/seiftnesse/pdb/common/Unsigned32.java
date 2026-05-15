package pl.seiftnesse.pdb.common;

public final class Unsigned32 {

    private Unsigned32() {}

    public static Integer checkedAdd(int value, int offset) {
        int limit = ~offset;
        if (Integer.compareUnsigned(value, limit) > 0) return null;
        return value + offset;
    }

    public static Integer checkedSub(int value, int other) {
        if (Integer.compareUnsigned(value, other) < 0) return null;
        return value - other;
    }

    public static int saturatingAdd(int value, int offset) {
        long sum = (value & 0xFFFF_FFFFL) + (offset & 0xFFFF_FFFFL);
        return sum > 0xFFFF_FFFFL ? 0xFFFF_FFFF : (int) sum;
    }

    public static int saturatingSub(int value, int other) {
        return Integer.compareUnsigned(value, other) < 0 ? 0 : value - other;
    }

    public static int wrappingAdd(int value, int offset) {
        return value + offset;
    }

    public static int wrappingSub(int value, int other) {
        return value - other;
    }
}
