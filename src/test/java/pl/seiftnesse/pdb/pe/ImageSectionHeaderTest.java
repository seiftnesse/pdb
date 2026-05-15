package pl.seiftnesse.pdb.pe;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.ParseBuffer;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ImageSectionHeaderTest {

    @Test
    void parseRecord() throws Exception {
        byte[] data = new byte[]{
                0x2E, 0x64, 0x61, 0x74, 0x61, 0x00, 0x00, 0x00,
                0x48, 0x35, 0x09, 0x00, 0x00, (byte) 0xD0, 0x1E, 0x00,
                0x00, (byte) 0xFE, 0x00, 0x00, 0x00, (byte) 0xA2, 0x1E, 0x00,
                0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00,
                0x40, 0x00, 0x00, (byte) 0xC8
        };
        ParseBuffer buf = new ParseBuffer(data);
        ImageSectionHeader hdr = ImageSectionHeader.parse(buf);
        assertArrayEquals(new byte[]{0x2E, 0x64, 0x61, 0x74, 0x61, 0, 0, 0}, hdr.name());
        assertEquals(".data", hdr.nameAsString());
        assertEquals(0x93548, hdr.virtualSize());
        assertEquals(0x001E_D000, hdr.virtualAddress());
        assertEquals(0xFE00, hdr.sizeOfRawData());
        assertEquals(0x001E_A200, hdr.pointerToRawData());
        assertEquals(0, hdr.pointerToRelocations());
        assertEquals(0, hdr.pointerToLineNumbers());
        assertEquals(0, hdr.numberOfRelocations());
        assertEquals(0, hdr.numberOfLineNumbers());
        assertEquals(0xC800_0040, hdr.characteristics().value());
    }
}
