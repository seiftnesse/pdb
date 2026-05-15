package pl.seiftnesse.pdb.common;

public record PdbInternalRva(int value) implements Comparable<PdbInternalRva> {

    public PdbInternalRva add(int offset) {
        return new PdbInternalRva(value + offset);
    }

    public int sub(PdbInternalRva other) {
        return value - other.value;
    }

    public PdbInternalRva checkedAdd(int offset) {
        Integer v = Unsigned32.checkedAdd(value, offset);
        return v == null ? null : new PdbInternalRva(v);
    }

    public Integer checkedSub(PdbInternalRva other) {
        return Unsigned32.checkedSub(value, other.value);
    }

    public PdbInternalRva saturatingAdd(int offset) {
        return new PdbInternalRva(Unsigned32.saturatingAdd(value, offset));
    }

    public int saturatingSub(PdbInternalRva other) {
        return Unsigned32.saturatingSub(value, other.value);
    }

    public PdbInternalRva wrappingAdd(int offset) {
        return new PdbInternalRva(value + offset);
    }

    public int wrappingSub(PdbInternalRva other) {
        return value - other.value;
    }

    public long asUnsigned() {
        return value & 0xFFFF_FFFFL;
    }

    @Override
    public int compareTo(PdbInternalRva o) {
        return Integer.compareUnsigned(value, o.value);
    }

    @Override
    public String toString() {
        return String.format("0x%x", value);
    }
}
