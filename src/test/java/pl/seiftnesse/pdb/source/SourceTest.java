package pl.seiftnesse.pdb.source;

import org.junit.jupiter.api.Test;

import java.io.EOFException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SourceTest {

    private static Path makeTempFile(byte[] data) throws IOException {
        Path p = Files.createTempFile("pdb-source-test", ".bin");
        Files.write(p, data);
        p.toFile().deleteOnExit();
        return p;
    }

    @Test
    void basicReading() throws Exception {
        byte[] data = new byte[4096];
        data[42] = 42;
        try (FileSource src = new FileSource(makeTempFile(data))) {
            SourceView v = src.view(new SourceSlice[]{new SourceSlice(40, 4)});
            assertArrayEquals(new byte[]{0, 0, 42, 0}, v.asBytes());
        }
    }

    @Test
    void discontinuousReading() throws Exception {
        byte[] data = new byte[4096];
        data[42] = 42;
        data[88] = 88;
        try (FileSource src = new FileSource(makeTempFile(data))) {
            SourceView v = src.view(new SourceSlice[]{
                    new SourceSlice(88, 1),
                    new SourceSlice(40, 4)
            });
            assertArrayEquals(new byte[]{88, 0, 0, 42, 0}, v.asBytes());
        }
    }

    @Test
    void duplicateReading() throws Exception {
        byte[] data = new byte[4096];
        data[42] = 42;
        data[88] = 88;
        try (FileSource src = new FileSource(makeTempFile(data))) {
            SourceView v = src.view(new SourceSlice[]{
                    new SourceSlice(88, 1),
                    new SourceSlice(40, 4),
                    new SourceSlice(88, 1)
            });
            assertArrayEquals(new byte[]{88, 0, 0, 42, 0, 88}, v.asBytes());
        }
    }

    @Test
    void eofReading() throws Exception {
        byte[] data = new byte[4096];
        try (FileSource src = new FileSource(makeTempFile(data))) {
            assertThrows(EOFException.class, () ->
                    src.view(new SourceSlice[]{new SourceSlice(4095, 2)}));
        }
    }
}
