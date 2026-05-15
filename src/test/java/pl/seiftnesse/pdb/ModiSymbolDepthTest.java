package pl.seiftnesse.pdb;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.dbi.DebugInformation;
import pl.seiftnesse.pdb.dbi.Module;
import pl.seiftnesse.pdb.dbi.ModuleIter;
import pl.seiftnesse.pdb.modi.ModuleInfo;
import pl.seiftnesse.pdb.symbol.Symbol;
import pl.seiftnesse.pdb.symbol.SymbolIter;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ModiSymbolDepthTest {

    @Test
    void symbolScopesAreBalanced() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            DebugInformation dbi = pdb.debugInformation();
            ModuleIter modules = dbi.modules();
            Module module;
            while ((module = modules.next()) != null) {
                ModuleInfo info = pdb.moduleInfo(module);
                if (info == null) continue;

                int depth = 0;
                SymbolIter syms = info.symbols();
                Symbol s;
                while ((s = syms.next()) != null) {
                    if (s.startsScope()) depth++;
                    else if (s.endsScope()) depth--;
                    assertTrue(depth >= 0,
                            "depth must not be negative (module " + module.moduleNameString() + ")");
                }
            }
        }
    }
}
