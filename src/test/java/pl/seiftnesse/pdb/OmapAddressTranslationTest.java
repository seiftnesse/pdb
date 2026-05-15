package pl.seiftnesse.pdb;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.PdbInternalRva;
import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;
import pl.seiftnesse.pdb.common.Rva;
import pl.seiftnesse.pdb.omap.AddressMap;
import pl.seiftnesse.pdb.omap.PdbInternalRvaRange;
import pl.seiftnesse.pdb.omap.RvaRange;
import pl.seiftnesse.pdb.symbol.Symbol;
import pl.seiftnesse.pdb.symbol.SymbolData;
import pl.seiftnesse.pdb.symbol.SymbolIter;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class OmapAddressTranslationTest {

    @Test
    void omapSectionZero() throws Exception {
        assumeTrue(SymbolServerFixtures.ntkrnlmpAvailable(),
                "ntkrnlmp.pdb not downloaded — run scripts/download-fixtures.sh");

        try (Pdb pdb = SymbolServerFixtures.openNtkrnlmp()) {
            PdbInternalSectionOffset address = new PdbInternalSectionOffset(0x1234, 0);
            AddressMap map = pdb.addressMap();
            assertNull(map.pdbInternalSectionOffsetToRva(address));
        }
    }

    @Test
    void omapSymbol() throws Exception {
        assumeTrue(SymbolServerFixtures.ntkrnlmpAvailable(),
                "ntkrnlmp.pdb not downloaded — run scripts/download-fixtures.sh");

        try (Pdb pdb = SymbolServerFixtures.openNtkrnlmp()) {
            SymbolIter iter = pdb.globalSymbols().iter();
            SymbolData.PublicSymbol target = null;
            Symbol s;
            while ((s = iter.next()) != null) {
                SymbolData data;
                try {
                    data = s.parse();
                } catch (PdbException ignored) {
                    continue;
                }
                var name = data.name();
                if (name != null && "NtWaitForSingleObject".equals(name.toStringLossy())) {
                    if (data instanceof SymbolData.PublicSymbol pub) {
                        target = pub;
                        break;
                    }
                }
            }
            assertNotNull(target, "NtWaitForSingleObject not found");
            assertEquals(new PdbInternalSectionOffset(0xc, 0x0004_aeb0), target.offset());

            AddressMap map = pdb.addressMap();
            assertEquals(new Rva(0x0037_68c0), map.pdbInternalSectionOffsetToRva(target.offset()));
        }
    }

    private static List<RvaRange> collect(pl.seiftnesse.pdb.PdbIterator<RvaRange> iter) throws Exception {
        List<RvaRange> result = new ArrayList<>();
        RvaRange r;
        while ((r = iter.next()) != null) result.add(r);
        return result;
    }

    @Test
    void omapRange() throws Exception {
        assumeTrue(SymbolServerFixtures.ntkrnlmpAvailable(),
                "ntkrnlmp.pdb not downloaded — run scripts/download-fixtures.sh");

        try (Pdb pdb = SymbolServerFixtures.openNtkrnlmp()) {
            AddressMap map = pdb.addressMap();

            List<RvaRange> ranges = collect(map.rvaRanges(new PdbInternalRvaRange(
                    new PdbInternalRva(0x10b0), new PdbInternalRva(0x10c6))));
            assertEquals(2, ranges.size());
            assertEquals(new RvaRange(new Rva(0x15dec), new Rva(0x15df9)), ranges.get(0));
            assertEquals(new RvaRange(new Rva(0x2da00), new Rva(0x2da02)), ranges.get(1));

            ranges = collect(map.rvaRanges(new PdbInternalRvaRange(
                    new PdbInternalRva(0x0), new PdbInternalRva(0x1010))));
            assertEquals(1, ranges.size());
            assertEquals(new RvaRange(new Rva(0x15d44), new Rva(0x15d4c)), ranges.get(0));

            ranges = collect(map.rvaRanges(new PdbInternalRvaRange(
                    new PdbInternalRva(0x5e_4fe0), new PdbInternalRva(0x5e_8000))));
            assertEquals(1, ranges.size());
            assertEquals(new RvaRange(new Rva(0x005e_5fe0), new Rva(0x5e_6000)), ranges.get(0));

            ranges = collect(map.rvaRanges(new PdbInternalRvaRange(
                    new PdbInternalRva(0x0), new PdbInternalRva(0x100))));
            assertEquals(0, ranges.size());

            ranges = collect(map.rvaRanges(new PdbInternalRvaRange(
                    new PdbInternalRva(0x005e_8000), new PdbInternalRva(0x005e_9000))));
            assertEquals(0, ranges.size());
        }
    }
}
