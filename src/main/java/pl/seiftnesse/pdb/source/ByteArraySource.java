package pl.seiftnesse.pdb.source;

public final class ByteArraySource implements Source {

    private final byte[] data;

    public ByteArraySource(byte[] data) {
        this.data = data;
    }

    @Override
    public SourceView view(SourceSlice[] slices) {
        int total = 0;
        for (SourceSlice s : slices) {
            total += s.size();
        }
        byte[] out = new byte[total];
        int outPos = 0;
        for (SourceSlice s : slices) {
            System.arraycopy(data, (int) s.offset(), out, outPos, s.size());
            outPos += s.size();
        }
        return new ByteArraySourceView(out);
    }
}
