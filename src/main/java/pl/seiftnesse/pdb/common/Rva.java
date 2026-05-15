package pl.seiftnesse.pdb.common;

public record Rva(int value) implements Comparable<Rva> {

    public Rva add(int offset) {
        return new Rva(value + offset);
    }

    public int sub(Rva other) {
        return value - other.value;
    }

    public Rva checkedAdd(int offset) {
        Integer v = Unsigned32.checkedAdd(value, offset);
        return v == null ? null : new Rva(v);
    }

    public Integer checkedSub(Rva other) {
        return Unsigned32.checkedSub(value, other.value);
    }

    public Rva saturatingAdd(int offset) {
        return new Rva(Unsigned32.saturatingAdd(value, offset));
    }

    public int saturatingSub(Rva other) {
        return Unsigned32.saturatingSub(value, other.value);
    }

    public Rva wrappingAdd(int offset) {
        return new Rva(value + offset);
    }

    public int wrappingSub(Rva other) {
        return value - other.value;
    }

    public long asUnsigned() {
        return value & 0xFFFF_FFFFL;
    }

    @Override
    public int compareTo(Rva o) {
        return Integer.compareUnsigned(value, o.value);
    }

    @Override
    public String toString() {
        return String.format("0x%x", value);
    }
}
