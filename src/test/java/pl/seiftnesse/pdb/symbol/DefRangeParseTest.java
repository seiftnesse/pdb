package pl.seiftnesse.pdb.symbol;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;
import pl.seiftnesse.pdb.common.Register;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DefRangeParseTest {

    private static byte[] bytes(int... values) {
        byte[] out = new byte[values.length];
        for (int i = 0; i < values.length; i++) out[i] = (byte) values[i];
        return out;
    }

    @Test
    void defRangeFramePointerRel() throws Exception {
        byte[] data = bytes(
                0x42, 0x11,
                0xf8, 0xff, 0xff, 0xff,
                0x20, 0x00, 0x00, 0x00,
                0x01, 0x00,
                0x10, 0x00
        );
        SymbolData.DefRangeFramePointerRel d = (SymbolData.DefRangeFramePointerRel)
                SymbolDataParser.parse(data, 0, data.length);
        assertEquals(-8, d.offsetToFramePointer());
        assertEquals(new PdbInternalSectionOffset(1, 0x20), d.range().start());
        assertEquals(0x10, d.range().sizeInBytes());
        assertEquals(0, d.gaps().size());
    }

    @Test
    void defRangeFramePointerRelWithGaps() throws Exception {
        byte[] data = bytes(
                0x42, 0x11,
                0x10, 0x00, 0x00, 0x00,
                0x40, 0x00, 0x00, 0x00,
                0x01, 0x00,
                0x20, 0x00,
                0x05, 0x00, 0x03, 0x00,
                0x10, 0x00, 0x02, 0x00
        );
        SymbolData.DefRangeFramePointerRel d = (SymbolData.DefRangeFramePointerRel)
                SymbolDataParser.parse(data, 0, data.length);
        assertEquals(0x10, d.offsetToFramePointer());
        assertEquals(2, d.gaps().size());
        assertEquals(new SymbolData.AddressGap(5, 3), d.gaps().get(0));
        assertEquals(new SymbolData.AddressGap(0x10, 2), d.gaps().get(1));
    }

    @Test
    void defRangeRegister() throws Exception {
        byte[] data = bytes(
                0x41, 0x11,
                0x11, 0x01,
                0x00, 0x00,
                0x00, 0x00, 0x00, 0x00,
                0x01, 0x00,
                0x08, 0x00
        );
        SymbolData.DefRangeRegister d = (SymbolData.DefRangeRegister)
                SymbolDataParser.parse(data, 0, data.length);
        assertEquals(new Register(0x111), d.register());
        assertEquals(0, d.attributes());
        assertEquals(8, d.range().sizeInBytes());
    }

    @Test
    void defRangeFramePointerRelFullScope() throws Exception {
        byte[] data = bytes(
                0x44, 0x11,
                0xe8, 0xff, 0xff, 0xff
        );
        SymbolData.DefRangeFramePointerRelFullScope d = (SymbolData.DefRangeFramePointerRelFullScope)
                SymbolDataParser.parse(data, 0, data.length);
        assertEquals(-24, d.offsetToFramePointer());
    }

    @Test
    void defRangeRegisterRel() throws Exception {
        byte[] data = bytes(
                0x45, 0x11,
                0x07, 0x01,
                0x00, 0x00,
                0x08, 0x00, 0x00, 0x00,
                0x10, 0x00, 0x00, 0x00,
                0x01, 0x00,
                0x20, 0x00
        );
        SymbolData.DefRangeRegisterRel d = (SymbolData.DefRangeRegisterRel)
                SymbolDataParser.parse(data, 0, data.length);
        assertEquals(new Register(0x107), d.baseRegister());
        assertEquals(0, d.flags());
        assertEquals(8, d.basePointerOffset());
        assertEquals(0x10, d.range().start().offset());
        assertEquals(0x20, d.range().sizeInBytes());
    }

    @Test
    void defRangeSubField() throws Exception {
        byte[] data = bytes(
                0x40, 0x11,
                0x00, 0x00, 0x00, 0x00,
                0x04, 0x00, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00,
                0x01, 0x00,
                0x10, 0x00
        );
        SymbolData.DefRangeSubField d = (SymbolData.DefRangeSubField)
                SymbolDataParser.parse(data, 0, data.length);
        assertEquals(0, d.program());
        assertEquals(4, d.offsetInParent());
        assertEquals(0x10, d.range().sizeInBytes());
    }
}
