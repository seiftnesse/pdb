package pl.seiftnesse.pdb;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;
import pl.seiftnesse.pdb.common.RawString;
import pl.seiftnesse.pdb.globals.NameTable;
import pl.seiftnesse.pdb.globals.PublicSymbolIndex;
import pl.seiftnesse.pdb.symbol.Symbol;
import pl.seiftnesse.pdb.symbol.SymbolData;
import pl.seiftnesse.pdb.symbol.SymbolIter;
import pl.seiftnesse.pdb.symbol.SymbolTable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class PublicSymbolIndexTest {

    @Test
    void fooPdbPsiHeader() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            PublicSymbolIndex psi = pdb.publicSymbolIndex();
            assertEquals(0x1000, psi.nameTable().numBuckets());
            assertTrue(psi.nameTable().numRecords() > 0, "PSI must have records");
            assertTrue(psi.addressMapSize() > 0, "PSI must have address map entries");
        }
    }

    @Test
    void fooPdbPsiLookupByName() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            PublicSymbolIndex psi = pdb.publicSymbolIndex();
            SymbolTable gss = pdb.globalSymbols();

            SymbolData.PublicSymbol firstPub = null;
            SymbolIter it = gss.iter();
            Symbol s;
            int scanned = 0;
            while ((s = it.next()) != null && scanned < 1000) {
                try {
                    SymbolData data = s.parse();
                    if (data instanceof SymbolData.PublicSymbol pub && !pub.name().isEmpty()) {
                        firstPub = pub;
                        break;
                    }
                } catch (PdbException ignored) {
                }
                scanned++;
            }
            assumeTrue(firstPub != null, "no PublicSymbol found in foo.pdb");

            SymbolData.PublicSymbol found = psi.findByName(firstPub.name().toStringLossy());
            assertNotNull(found);
            assertEquals(firstPub.offset(), found.offset());
        }
    }

    @Test
    void fooPdbPsiLookupByOffset() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            PublicSymbolIndex psi = pdb.publicSymbolIndex();
            SymbolTable gss = pdb.globalSymbols();

            SymbolData.PublicSymbol someFunction = null;
            SymbolIter it = gss.iter();
            Symbol s;
            while ((s = it.next()) != null) {
                try {
                    SymbolData data = s.parse();
                    if (data instanceof SymbolData.PublicSymbol pub && pub.function() && !pub.name().isEmpty()) {
                        someFunction = pub;
                        break;
                    }
                } catch (PdbException ignored) {
                }
            }
            assumeTrue(someFunction != null, "no function PublicSymbol in foo.pdb");

            SymbolData.PublicSymbol found = psi.findByOffset(someFunction.offset());
            assertNotNull(found);
            assertEquals(someFunction.name(), found.name());
        }
    }

    @Test
    void fooPdbPsiLookupKnownNamesByName() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            PublicSymbolIndex psi = pdb.publicSymbolIndex();

            SymbolData.PublicSymbol mainSym = psi.findByName("main");
            assertNotNull(mainSym, "expected 'main' in foo.pdb publics");
            assertTrue(mainSym.function());
            assertEquals(new PdbInternalSectionOffset(1, 21856), mainSym.offset());
            assertEquals(RawString.of("main"), mainSym.name());

            SymbolData.PublicSymbol printfSym = psi.findByName("printf");
            assertNotNull(printfSym);
            assertEquals(new PdbInternalSectionOffset(1, 22064), printfSym.offset());

            SymbolData.PublicSymbol fltused = psi.findByName("_fltused");
            assertNotNull(fltused);
            assertEquals(new PdbInternalSectionOffset(3, 0), fltused.offset());
        }
    }

    @Test
    void fooPdbPsiLookupKnownNameByOffset() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            PublicSymbolIndex psi = pdb.publicSymbolIndex();

            SymbolData.PublicSymbol main = psi.findByOffset(new PdbInternalSectionOffset(1, 21856));
            assertNotNull(main);
            assertEquals(RawString.of("main"), main.name());

            SymbolData.PublicSymbol fltused = psi.findByOffset(new PdbInternalSectionOffset(3, 0));
            assertNotNull(fltused);
            assertEquals(RawString.of("_fltused"), fltused.name());
        }
    }

    @Test
    void fooPdbPsiCaseInsensitive() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            PublicSymbolIndex psi = pdb.publicSymbolIndex();
            SymbolData.PublicSymbol lower = psi.findByName("printf");
            SymbolData.PublicSymbol upper = psi.findByName("PRINTF");
            SymbolData.PublicSymbol mixed = psi.findByName("PrInTf");
            assertNotNull(lower);
            assertNotNull(upper);
            assertNotNull(mixed);
            assertEquals(lower.offset(), upper.offset());
            assertEquals(lower.offset(), mixed.offset());
        }
    }

    @Test
    void fooPdbPsiMissReturnsNull() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            PublicSymbolIndex psi = pdb.publicSymbolIndex();
            assertNull(psi.findByName("__no_such_public_symbol_xyz__"));
            assertNull(psi.findByOffset(new PdbInternalSectionOffset(999, 0x7FFF_FFFF)));
        }
    }

    @Test
    void ntkrnlmpPsiLookupKnownSymbol() throws Exception {
        assumeTrue(SymbolServerFixtures.ntkrnlmpAvailable());
        try (Pdb pdb = SymbolServerFixtures.openNtkrnlmp()) {
            PublicSymbolIndex psi = pdb.publicSymbolIndex();
            assertTrue(psi.nameTable().numRecords() > 10000,
                    "ntkrnlmp.pdb PSI must have many records, got " + psi.nameTable().numRecords());

            SymbolData.PublicSymbol nt = psi.findByName("NtWaitForSingleObject");
            assertNotNull(nt, "expected to find NtWaitForSingleObject in ntkrnlmp PSI");
            assertEquals(new PdbInternalSectionOffset(0xc, 0x0004_aeb0), nt.offset());

            SymbolData.PublicSymbol byAddr = psi.findByOffset(nt.offset());
            assertNotNull(byAddr);
            assertEquals(nt.name(), byAddr.name());
        }
    }
}
