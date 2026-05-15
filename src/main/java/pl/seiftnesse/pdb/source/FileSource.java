package pl.seiftnesse.pdb.source;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Path;

public final class FileSource implements Source {

    private final RandomAccessFile raf;

    public FileSource(Path path) throws IOException {
        this.raf = new RandomAccessFile(path.toFile(), "r");
    }

    @Override
    public SourceView view(SourceSlice[] slices) throws IOException {
        int total = 0;
        for (SourceSlice s : slices) {
            total += s.size();
        }
        byte[] out = new byte[total];
        int outPos = 0;
        for (SourceSlice s : slices) {
            raf.seek(s.offset());
            raf.readFully(out, outPos, s.size());
            outPos += s.size();
        }
        return new ByteArraySourceView(out);
    }

    @Override
    public void close() throws IOException {
        raf.close();
    }
}
