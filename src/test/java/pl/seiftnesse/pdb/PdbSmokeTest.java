package pl.seiftnesse.pdb;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.dbi.DebugInformation;
import pl.seiftnesse.pdb.dbi.Module;
import pl.seiftnesse.pdb.dbi.ModuleIter;
import pl.seiftnesse.pdb.pdbi.PdbInformation;
import pl.seiftnesse.pdb.source.FileSource;
import pl.seiftnesse.pdb.symbol.Symbol;
import pl.seiftnesse.pdb.symbol.SymbolData;
import pl.seiftnesse.pdb.symbol.SymbolIter;
import pl.seiftnesse.pdb.symbol.SymbolTable;
import pl.seiftnesse.pdb.tpi.Item;
import pl.seiftnesse.pdb.tpi.ItemIter;
import pl.seiftnesse.pdb.tpi.TypeData;
import pl.seiftnesse.pdb.tpi.TypeInformation;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PdbSmokeTest {

    private static Path fixture() {
        return Path.of("src", "test", "resources", "foo.pdb");
    }

    @Test
    void opensFile() throws Exception {
        try (Pdb pdb = Pdb.open(new FileSource(fixture()))) {
            PdbInformation info = pdb.pdbInformation();
            assertNotNull(info.guid());
        }
    }

    @Test
    void iteratesGlobalSymbols() throws Exception {
        try (Pdb pdb = Pdb.open(new FileSource(fixture()))) {
            SymbolTable table = pdb.globalSymbols();
            SymbolIter it = table.iter();
            int publicFunctions = 0;
            Symbol s;
            while ((s = it.next()) != null) {
                try {
                    SymbolData data = s.parse();
                    if (data instanceof SymbolData.PublicSymbol pub && pub.function()) {
                        publicFunctions++;
                    }
                } catch (PdbException e) {
                    if (e.kind() != PdbException.Kind.UNIMPLEMENTED_SYMBOL_KIND) {
                        throw e;
                    }
                }
            }
            assertTrue(publicFunctions > 0, "expected at least one public function");
        }
    }

    @Test
    void iteratesDebugInfoModules() throws Exception {
        try (Pdb pdb = Pdb.open(new FileSource(fixture()))) {
            DebugInformation dbi = pdb.debugInformation();
            ModuleIter modules = dbi.modules();
            int count = 0;
            Module m;
            while ((m = modules.next()) != null) {
                assertNotNull(m.moduleName());
                count++;
            }
            assertTrue(count > 0, "expected at least one module");
        }
    }

    @Test
    void iteratesTypes() throws Exception {
        try (Pdb pdb = Pdb.open(new FileSource(fixture()))) {
            TypeInformation tpi = pdb.typeInformation();
            ItemIter<?, TypeData> iter = tpi.iter();
            int parsed = 0;
            Item<?, TypeData> item;
            while ((item = iter.next()) != null) {
                try {
                    TypeData td = item.parse();
                    assertNotNull(td);
                    parsed++;
                } catch (PdbException e) {
                    if (e.kind() != PdbException.Kind.UNIMPLEMENTED_TYPE_KIND) {
                        throw e;
                    }
                }
            }
            assertTrue(parsed > 100, "expected many parsed type records, got " + parsed);
        }
    }
}
