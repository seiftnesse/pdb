package pl.seiftnesse.pdb.symbol;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.IdIndex;
import pl.seiftnesse.pdb.common.SymbolIndex;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class InlineSite2ParseTest {

    private static byte[] bytes(int... values) {
        byte[] out = new byte[values.length];
        for (int i = 0; i < values.length; i++) out[i] = (byte) values[i];
        return out;
    }

    @Test
    void inlineSiteHasNullInvocations() throws Exception {
        byte[] data = bytes(
                0x4d, 0x11,
                0x10, 0x00, 0x00, 0x00,
                0x20, 0x00, 0x00, 0x00,
                0x01, 0x16, 0x00, 0x00,
                0x0b, 0x03, 0x06, 0x0a, 0x00, 0x00
        );
        SymbolData.InlineSite s = (SymbolData.InlineSite) SymbolDataParser.parse(data, 0, data.length);
        assertEquals(new SymbolIndex(0x10), s.parent());
        assertEquals(new SymbolIndex(0x20), s.end());
        assertEquals(new IdIndex(0x1601), s.inlinee());
        assertNull(s.invocations());
        assertNotNull(s.annotations());
    }

    @Test
    void inlineSite2HasInvocations() throws Exception {
        byte[] data = bytes(
                0x5d, 0x11,
                0x10, 0x00, 0x00, 0x00,
                0x20, 0x00, 0x00, 0x00,
                0x01, 0x16, 0x00, 0x00,
                0x07, 0x00, 0x00, 0x00,
                0x0b, 0x03, 0x06, 0x0a, 0x00, 0x00
        );
        SymbolData.InlineSite s = (SymbolData.InlineSite) SymbolDataParser.parse(data, 0, data.length);
        assertEquals(new SymbolIndex(0x10), s.parent());
        assertEquals(new SymbolIndex(0x20), s.end());
        assertEquals(new IdIndex(0x1601), s.inlinee());
        assertEquals(Integer.valueOf(7), s.invocations());
        assertNotNull(s.annotations());
    }
}
