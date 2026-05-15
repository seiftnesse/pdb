package pl.seiftnesse.pdb.tpi;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.RawString;
import pl.seiftnesse.pdb.common.TypeIndex;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TypeDataVTableTest {

    private static byte[] bytes(int... values) {
        byte[] out = new byte[values.length];
        for (int i = 0; i < values.length; i++) out[i] = (byte) values[i];
        return out;
    }

    @Test
    void vtshapeEvenCount() throws Exception {
        byte[] data = bytes(
                0x0a, 0x00,
                0x04, 0x00,
                0x65,
                0x70
        );
        TypeData.VTableShape vts = (TypeData.VTableShape) TypeDataParser.parse(new ParseBuffer(data));
        assertEquals(List.of(
                TypeData.VTableSlotKind.NEAR32,
                TypeData.VTableSlotKind.FAR32,
                TypeData.VTableSlotKind.NEAR16,
                TypeData.VTableSlotKind.UNUSED
        ), vts.descriptors());
    }

    @Test
    void vtshapeOddCount() throws Exception {
        byte[] data = bytes(
                0x0a, 0x00,
                0x03, 0x00,
                0x05,
                0x06
        );
        TypeData.VTableShape vts = (TypeData.VTableShape) TypeDataParser.parse(new ParseBuffer(data));
        assertEquals(3, vts.descriptors().size());
        assertEquals(TypeData.VTableSlotKind.NEAR32, vts.descriptors().get(0));
        assertEquals(TypeData.VTableSlotKind.NEAR16, vts.descriptors().get(1));
        assertEquals(TypeData.VTableSlotKind.FAR32, vts.descriptors().get(2));
    }

    @Test
    void vftableWithTwoMethods() throws Exception {
        byte[] data = bytes(
                0x1d, 0x15,
                0x10, 0x10, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00,
                0x05, 0x00, 0x00, 0x00,
                'f', '\0', 'g', '\0', '\0'
        );
        TypeData.VTable vt = (TypeData.VTable) TypeDataParser.parse(new ParseBuffer(data));
        assertEquals(new TypeIndex(0x1010), vt.owner());
        assertNull(vt.baseVtable());
        assertEquals(0, vt.offsetInObjectLayout());
        assertEquals(List.of(RawString.of("f"), RawString.of("g")), vt.methodNames());
    }

    @Test
    void vftableWithBase() throws Exception {
        byte[] data = bytes(
                0x1d, 0x15,
                0x10, 0x10, 0x00, 0x00,
                0x20, 0x10, 0x00, 0x00,
                0x08, 0x00, 0x00, 0x00,
                0x08, 0x00, 0x00, 0x00,
                'd', 't', 'o', 'r', '\0', '\0', '\0', '\0'
        );
        TypeData.VTable vt = (TypeData.VTable) TypeDataParser.parse(new ParseBuffer(data));
        assertEquals(new TypeIndex(0x1010), vt.owner());
        assertEquals(new TypeIndex(0x1020), vt.baseVtable());
        assertEquals(8, vt.offsetInObjectLayout());
        assertEquals(List.of(RawString.of("dtor")), vt.methodNames());
    }
}
