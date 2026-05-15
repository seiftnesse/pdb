package pl.seiftnesse.pdb.common;

public record TypeIndex(int value) implements ItemIndex {

    @Override
    public boolean isCrossModule() {
        return (value & 0x8000_0000) != 0;
    }

    @Override
    public String toString() {
        return String.format("0x%x", value);
    }
}
