package pl.seiftnesse.pdb;

import pl.seiftnesse.pdb.source.FileSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

final class SymbolServerFixtures {

    private SymbolServerFixtures() {}

    static final Path WNTDLL = Path.of("src", "test", "resources", "symbol_server",
            "0ea7c70545374958ad3307514bdfc8642-wntdll.pdb");

    static final Path NTKRNLMP = Path.of("src", "test", "resources", "symbol_server",
            "3844dbb920174967be7aa4a2c20430fa2-ntkrnlmp.pdb");

    static boolean wntdllAvailable() {
        return Files.isRegularFile(WNTDLL);
    }

    static boolean ntkrnlmpAvailable() {
        return Files.isRegularFile(NTKRNLMP);
    }

    static Pdb openWntdll() throws PdbException, IOException {
        return Pdb.open(new FileSource(WNTDLL));
    }

    static Pdb openNtkrnlmp() throws PdbException, IOException {
        return Pdb.open(new FileSource(NTKRNLMP));
    }
}
