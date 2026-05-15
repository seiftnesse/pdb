package pl.seiftnesse.pdb.source;

import java.io.IOException;

public interface Source extends AutoCloseable {

    SourceView view(SourceSlice[] slices) throws IOException;

    @Override
    default void close() throws IOException {
    }
}
