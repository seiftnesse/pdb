package pl.seiftnesse.pdb;

import pl.seiftnesse.pdb.source.FileSource;

import java.io.IOException;
import java.nio.file.Path;

final class Fixtures {

    private Fixtures() {}

    static Path foo() {
        return Path.of("src", "test", "resources", "foo.pdb");
    }

    static Pdb openFoo() throws PdbException, IOException {
        return Pdb.open(new FileSource(foo()));
    }
}
