package pl.seiftnesse.pdb.source;

public final class ByteArraySourceView implements SourceView {

    private final byte[] bytes;

    public ByteArraySourceView(byte[] bytes) {
        this.bytes = bytes;
    }

    @Override
    public byte[] asBytes() {
        return bytes;
    }

    @Override
    public int length() {
        return bytes.length;
    }
}
