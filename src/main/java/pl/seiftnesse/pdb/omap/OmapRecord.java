package pl.seiftnesse.pdb.omap;

public record OmapRecord(int sourceAddress, int targetAddress) implements Comparable<OmapRecord> {

    public int translate(int address) {
        return (address - sourceAddress) + targetAddress;
    }

    @Override
    public int compareTo(OmapRecord o) {
        return Integer.compareUnsigned(sourceAddress, o.sourceAddress);
    }
}
