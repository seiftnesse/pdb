package pl.seiftnesse.pdb.omap;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.pe.ImageSectionHeader;
import pl.seiftnesse.pdb.pe.SectionCharacteristics;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AddressMapTest {

    private static ImageSectionHeader section(int virtualAddress) {
        return new ImageSectionHeader(
                new byte[8], 0, virtualAddress, 0, 0, 0, 0, 0, 0,
                new SectionCharacteristics(0));
    }

    @Test
    void getVirtualAddress() {
        AddressMap map = new AddressMap(List.of(section(0x1000_0000)), null, null, null);
        assertEquals(0x1000_1234, map.pdbInternalSectionOffsetToInternalRva(
                new pl.seiftnesse.pdb.common.PdbInternalSectionOffset(1, 0x1234)).value());
        assertNull(map.pdbInternalSectionOffsetToInternalRva(
                new pl.seiftnesse.pdb.common.PdbInternalSectionOffset(2, 0x1234)));
        assertNull(map.pdbInternalSectionOffsetToInternalRva(
                new pl.seiftnesse.pdb.common.PdbInternalSectionOffset(0, 0x1234)));
    }
}
