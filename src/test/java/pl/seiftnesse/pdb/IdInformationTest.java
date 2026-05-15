package pl.seiftnesse.pdb;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.IdIndex;
import pl.seiftnesse.pdb.tpi.IdInformation;
import pl.seiftnesse.pdb.tpi.Item;
import pl.seiftnesse.pdb.tpi.ItemFinder;
import pl.seiftnesse.pdb.tpi.ItemIter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class IdInformationTest {

    @Test
    void missingIpi() throws Exception {
        assumeTrue(SymbolServerFixtures.wntdllAvailable(),
                "wntdll.pdb not downloaded — run scripts/download-fixtures.sh");

        try (Pdb pdb = SymbolServerFixtures.openWntdll()) {
            IdInformation idi = pdb.idInformation();

            assertEquals(0, idi.len());
            assertTrue(idi.isEmpty());

            ItemIter<?, ?> it = idi.iter();
            assertNull(it.next(), "empty IPI must yield no items");

            ItemFinder<IdIndex, ?> finder = idi.finder();
            assertEquals(new IdIndex(0), finder.maxIndex());
            assertThrows(PdbException.class, () -> finder.find(new IdIndex(0)));
            assertThrows(PdbException.class, () -> finder.find(new IdIndex(4097)));
        }
    }
}
