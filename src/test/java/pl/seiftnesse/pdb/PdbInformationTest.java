package pl.seiftnesse.pdb;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.pdbi.PdbInformation;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PdbInformationTest {

    @Test
    void pdbInfo() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            PdbInformation info = pdb.pdbInformation();
            assertEquals(2, info.age());
            assertEquals(UUID.fromString("2b3c3fa5-5a2e-44b8-8bba-c3300ff69f62"), info.guid());
            assertEquals(0x587B_A621, info.signature());
        }
    }
}
