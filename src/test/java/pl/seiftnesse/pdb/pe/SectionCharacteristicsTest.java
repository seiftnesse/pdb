package pl.seiftnesse.pdb.pe;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.ParseBuffer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SectionCharacteristicsTest {

    @Test
    void parseBasic() throws Exception {
        ParseBuffer buf = new ParseBuffer(new byte[]{0x40, 0x00, 0x00, (byte) 0xC8});
        SectionCharacteristics ch = new SectionCharacteristics(buf.parseU32());
        assertEquals(0xC800_0040, ch.value());
        assertTrue(ch.initializedData());
        assertTrue(ch.notPaged());
        assertTrue(ch.read());
        assertTrue(ch.write());
        assertNull(ch.alignment());
    }

    @Test
    void alignmentNoPad() {
        SectionCharacteristics ch = new SectionCharacteristics(SectionCharacteristics.IMAGE_SCN_TYPE_NO_PAD);
        assertEquals(Integer.valueOf(1), ch.alignment());
    }

    @Test
    void alignmentExplicit() {
        SectionCharacteristics ch = new SectionCharacteristics(SectionCharacteristics.IMAGE_SCN_ALIGN_64BYTES);
        assertEquals(Integer.valueOf(64), ch.alignment());
    }
}
