package pl.seiftnesse.pdb.common;

import java.util.OptionalInt;

public record PdbInternalSectionOffset(int section, int offset) {

    public boolean isValid() {
        return section != 0;
    }

    public PdbInternalSectionOffset add(int delta) {
        return new PdbInternalSectionOffset(section, offset + delta);
    }

    public PdbInternalSectionOffset checkedAdd(int delta) {
        Integer v = Unsigned32.checkedAdd(offset, delta);
        return v == null ? null : new PdbInternalSectionOffset(section, v);
    }

    public PdbInternalSectionOffset saturatingAdd(int delta) {
        return new PdbInternalSectionOffset(section, Unsigned32.saturatingAdd(offset, delta));
    }

    public PdbInternalSectionOffset wrappingAdd(int delta) {
        return new PdbInternalSectionOffset(section, offset + delta);
    }

    public OptionalInt partialCompareTo(PdbInternalSectionOffset other) {
        if (section != other.section) return OptionalInt.empty();
        return OptionalInt.of(Integer.compareUnsigned(offset, other.offset));
    }
}
