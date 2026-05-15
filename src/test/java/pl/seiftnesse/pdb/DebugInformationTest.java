package pl.seiftnesse.pdb;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.dbi.MachineType;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DebugInformationTest {

    @Test
    void pdbInfo() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            MachineType mt = pdb.debugInformation().machineType();
            assertEquals(MachineType.AMD64, mt);
        }
    }
}
