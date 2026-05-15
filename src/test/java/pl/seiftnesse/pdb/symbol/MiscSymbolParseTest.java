package pl.seiftnesse.pdb.symbol;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;
import pl.seiftnesse.pdb.common.RawString;
import pl.seiftnesse.pdb.common.Register;
import pl.seiftnesse.pdb.common.TypeIndex;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MiscSymbolParseTest {

    private static byte[] bytes(int... values) {
        byte[] out = new byte[values.length];
        for (int i = 0; i < values.length; i++) out[i] = (byte) values[i];
        return out;
    }

    @Test
    void frameCookieXorStackPointer() throws Exception {
        byte[] data = bytes(
                0x3a, 0x11,
                0xf8, 0xff, 0xff, 0xff,
                0x07, 0x01,
                0x01,
                0x00
        );
        SymbolData.FrameCookie f = (SymbolData.FrameCookie)
                SymbolDataParser.parse(data, 0, data.length);
        assertEquals(-8, f.offset());
        assertEquals(new Register(0x107), f.register());
        assertEquals(SymbolData.FrameCookieKind.XOR_STACK_POINTER, f.cookieKind());
        assertEquals(0, f.flags());
    }

    @Test
    void callSiteInfo() throws Exception {
        byte[] data = bytes(
                0x39, 0x11,
                0x00, 0x10, 0x00, 0x00,
                0x01, 0x00,
                0x00, 0x00,
                0x16, 0x10, 0x00, 0x00
        );
        SymbolData.CallSiteInfo c = (SymbolData.CallSiteInfo)
                SymbolDataParser.parse(data, 0, data.length);
        assertEquals(new PdbInternalSectionOffset(1, 0x1000), c.offset());
        assertEquals(new TypeIndex(0x1016), c.functionType());
    }

    @Test
    void heapAllocSite() throws Exception {
        byte[] data = bytes(
                0x5e, 0x11,
                0x00, 0x20, 0x00, 0x00,
                0x02, 0x00,
                0x05, 0x00,
                0x20, 0x10, 0x00, 0x00
        );
        SymbolData.HeapAllocationSite h = (SymbolData.HeapAllocationSite)
                SymbolDataParser.parse(data, 0, data.length);
        assertEquals(new PdbInternalSectionOffset(2, 0x2000), h.offset());
        assertEquals(5, h.instructionSize());
        assertEquals(new TypeIndex(0x1020), h.functionType());
    }

    @Test
    void envBlockEditAndContinue() throws Exception {
        byte[] data = bytes(
                0x3d, 0x11,
                0x01,
                'c', 'w', 'd', 0,
                'c', ':', 0,
                's', 'r', 'c', 0,
                'f', '.', 'c', 0,
                0
        );
        SymbolData.EnvBlock e = (SymbolData.EnvBlock)
                SymbolDataParser.parse(data, 0, data.length);
        assertTrue(e.editAndContinue());
        assertEquals(2, e.entries().size());
        assertEquals(RawString.of("cwd"), e.entries().get(0).key());
        assertEquals(RawString.of("c:"), e.entries().get(0).value());
        assertEquals(RawString.of("src"), e.entries().get(1).key());
        assertEquals(RawString.of("f.c"), e.entries().get(1).value());
    }

    @Test
    void envBlockEmpty() throws Exception {
        byte[] data = bytes(
                0x3d, 0x11,
                0x00,
                0x00
        );
        SymbolData.EnvBlock e = (SymbolData.EnvBlock)
                SymbolDataParser.parse(data, 0, data.length);
        assertFalse(e.editAndContinue());
        assertEquals(0, e.entries().size());
    }

    @Test
    void fileStatic() throws Exception {
        byte[] data = bytes(
                0x53, 0x11,
                0x16, 0x10, 0x00, 0x00,
                0x14, 0x00, 0x00, 0x00,
                0x00, 0x00,
                's', 'C', 'o', 'u', 'n', 't', 0
        );
        SymbolData.FileStatic f = (SymbolData.FileStatic)
                SymbolDataParser.parse(data, 0, data.length);
        assertEquals(new TypeIndex(0x1016), f.typeIndex());
        assertEquals(0x14, f.moduleFilenameOffset());
        assertEquals(RawString.of("sCount"), f.name());
    }
}
