package pl.seiftnesse.pdb.common;

import java.util.OptionalInt;

public record SectionOffset(int section, int offset) {

    public boolean isValid() {
        return section != 0;
    }

    public SectionOffset add(int delta) {
        return new SectionOffset(section, offset + delta);
    }

    public SectionOffset checkedAdd(int delta) {
        Integer v = Unsigned32.checkedAdd(offset, delta);
        return v == null ? null : new SectionOffset(section, v);
    }

    public SectionOffset saturatingAdd(int delta) {
        return new SectionOffset(section, Unsigned32.saturatingAdd(offset, delta));
    }

    public SectionOffset wrappingAdd(int delta) {
        return new SectionOffset(section, offset + delta);
    }

    public OptionalInt partialCompareTo(SectionOffset other) {
        if (section != other.section) return OptionalInt.empty();
        return OptionalInt.of(Integer.compareUnsigned(offset, other.offset));
    }
}
