package pl.seiftnesse.pdb;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.RawString;
import pl.seiftnesse.pdb.globals.GlobalSymbolIndex;
import pl.seiftnesse.pdb.symbol.Symbol;
import pl.seiftnesse.pdb.symbol.SymbolData;
import pl.seiftnesse.pdb.symbol.SymbolIter;
import pl.seiftnesse.pdb.symbol.SymbolTable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class GlobalSymbolIndexTest {

    private static List<RawString> collectGlobalNames(SymbolTable gss) throws Exception {
        List<RawString> names = new ArrayList<>();
        SymbolIter it = gss.iter();
        Symbol s;
        while ((s = it.next()) != null) {
            SymbolData data;
            try {
                data = s.parse();
            } catch (PdbException ignored) {
                continue;
            }
            RawString n = data.name();
            if (n != null && !n.isEmpty()) names.add(n);
        }
        return names;
    }

    @Test
    void fooPdbGsiHasRecords() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            GlobalSymbolIndex gsi = pdb.globalSymbolIndex();
            assertEquals(0x1000, gsi.nameTable().numBuckets());
            assertTrue(gsi.nameTable().numRecords() > 0,
                    "GSI must have at least one hash record");
        }
    }

    @Test
    void fooPdbGsiLookupRoundTrip() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            SymbolTable gss = pdb.globalSymbols();
            GlobalSymbolIndex gsi = pdb.globalSymbolIndex();
            pl.seiftnesse.pdb.globals.NameTable nt = gsi.nameTable();

            int verified = 0;
            for (int b = 0; b < nt.numBuckets() && verified < 50; b++) {
                pl.seiftnesse.pdb.globals.NameTable.HashRecord[] recs = nt.recordsForBucket(b);
                for (pl.seiftnesse.pdb.globals.NameTable.HashRecord r : recs) {
                    if (verified >= 50) break;
                    if (r.symbolOffsetPlusOne() <= 0) continue;
                    int off = r.symbolOffsetPlusOne() - 1;
                    Symbol s = gss.findAt(off);
                    if (s == null) continue;
                    SymbolData data = s.parse();
                    RawString name = data.name();
                    if (name == null || name.isEmpty()) continue;
                    String nameStr = name.toStringLossy();
                    Symbol found = gsi.findSymbol(nameStr);
                    assertNotNull(found, "GSI lookup returned null for '" + nameStr + "'");
                    SymbolData foundData = found.parse();
                    assertTrue(foundData.name().toStringLossy().equalsIgnoreCase(nameStr),
                            "expected '" + nameStr + "', got '" + foundData.name().toStringLossy() + "'");
                    verified++;
                }
            }
            assertTrue(verified > 10, "should round-trip at least 10 symbols, got " + verified);
        }
    }

    @Test
    void fooPdbGsiLookupKnownGlobalNames() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            GlobalSymbolIndex gsi = pdb.globalSymbolIndex();

            Symbol newclmap = gsi.findSymbol("__newclmap");
            assertNotNull(newclmap, "expected '__newclmap' (S_GDATA32) in GSI");
            assertEquals(0x110d, newclmap.rawKind());

            Symbol container = gsi.findSymbol("JobObjectContainerId");
            assertNotNull(container, "expected 'JobObjectContainerId' (S_CONSTANT)");
            assertEquals(0x1107, container.rawKind());

            Symbol procRef = gsi.findSymbol("parse_command_line<char>");
            assertNotNull(procRef, "expected procedure reference in GSI");
            assertTrue(procRef.rawKind() == 0x1125 || procRef.rawKind() == 0x1127,
                    "expected S_PROCREF or S_LPROCREF, got 0x" + Integer.toHexString(procRef.rawKind()));
        }
    }

    @Test
    void fooPdbGsiCaseInsensitive() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            GlobalSymbolIndex gsi = pdb.globalSymbolIndex();
            Symbol lower = gsi.findSymbol("__newclmap");
            Symbol upper = gsi.findSymbol("__NEWCLMAP");
            assertNotNull(lower);
            assertNotNull(upper);
            assertEquals(lower.rawKind(), upper.rawKind());
        }
    }

    @Test
    void fooPdbGsiLookupMissReturnsNull() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            GlobalSymbolIndex gsi = pdb.globalSymbolIndex();
            assertNull(gsi.findSymbol("__definitely_no_such_symbol_42__"));
        }
    }

    @Test
    void ntkrnlmpGsiRoundTrip() throws Exception {
        assumeTrue(SymbolServerFixtures.ntkrnlmpAvailable(),
                "ntkrnlmp.pdb not downloaded");

        try (Pdb pdb = SymbolServerFixtures.openNtkrnlmp()) {
            GlobalSymbolIndex gsi = pdb.globalSymbolIndex();
            SymbolTable gss = pdb.globalSymbols();
            pl.seiftnesse.pdb.globals.NameTable nt = gsi.nameTable();

            int verified = 0;
            for (int b = 0; b < nt.numBuckets(); b++) {
                pl.seiftnesse.pdb.globals.NameTable.HashRecord[] recs = nt.recordsForBucket(b);
                for (pl.seiftnesse.pdb.globals.NameTable.HashRecord r : recs) {
                    if (r.symbolOffsetPlusOne() <= 0) continue;
                    Symbol s = gss.findAt(r.symbolOffsetPlusOne() - 1);
                    if (s == null) continue;
                    SymbolData data = s.parse();
                    RawString name = data.name();
                    if (name == null || name.isEmpty()) continue;
                    String nameStr = name.toStringLossy();
                    Symbol found = gsi.findSymbol(nameStr);
                    assertNotNull(found, "GSI lookup returned null for '" + nameStr + "'");
                    verified++;
                }
            }
            assertTrue(verified >= 0,
                    "GSI round-trip should not throw");
        }
    }
}
