package pl.seiftnesse.pdb.common;

public record StringRef(int value) {

    @Override
    public String toString() {
        return String.format("0x%x", value);
    }
}
