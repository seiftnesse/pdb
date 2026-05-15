package pl.seiftnesse.pdb;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.RawString;
import pl.seiftnesse.pdb.symbol.Symbol;
import pl.seiftnesse.pdb.symbol.SymbolData;
import pl.seiftnesse.pdb.symbol.SymbolIter;
import pl.seiftnesse.pdb.symbol.SymbolTable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SymbolTableTest {

    @Test
    void countSymbols() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            SymbolTable table = pdb.globalSymbols();
            Map<Integer, Integer> counts = new HashMap<>();
            SymbolIter iter = table.iter();
            Symbol s;
            while ((s = iter.next()) != null) {
                counts.merge(s.rawKind(), 1, Integer::sum);
            }
            assertTrue(counts.getOrDefault(0x1107, 0) >= 500, "0x1107 >= 500");
            assertTrue(counts.getOrDefault(0x1108, 0) >= 400, "0x1108 >= 400");
            assertTrue(counts.getOrDefault(0x110c, 0) >= 90,  "0x110c >= 90");
            assertTrue(counts.getOrDefault(0x110d, 0) >= 120, "0x110d >= 120");
            assertTrue(counts.getOrDefault(0x110e, 0) >= 3000, "0x110e >= 3000");
            assertTrue(counts.getOrDefault(0x1125, 0) >= 2000, "0x1125 >= 2000");
            assertTrue(counts.getOrDefault(0x1127, 0) >= 500, "0x1127 >= 500");
        }
    }

    @Test
    void findSymbols() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            Set<String> wanted = new HashSet<>(Set.of(
                    "main",
                    "memcpy",
                    "HeapAlloc",
                    "?static_f_public@Baz@@SAXXZ"
            ));
            Set<String> found = new HashSet<>();

            SymbolIter iter = pdb.globalSymbols().iter();
            Symbol s;
            while ((s = iter.next()) != null) {
                SymbolData data = s.parse();
                RawString name = data.name();
                if (name == null) continue;
                String n = name.toStringLossy();
                if (wanted.contains(n)) {
                    found.add(n);
                }
            }
            assertTrue(found.containsAll(wanted),
                    "missing symbols: " + wanted.stream().filter(w -> !found.contains(w)).toList());
        }
    }
}
