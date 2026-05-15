package pl.seiftnesse.pdb.tpi;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.RawString;
import pl.seiftnesse.pdb.common.TypeIndex;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TypeDataClass2Test {

    private static byte[] bytes(int... values) {
        byte[] out = new byte[values.length];
        for (int i = 0; i < values.length; i++) out[i] = (byte) values[i];
        return out;
    }

    @Test
    void class2WithU32Property() throws Exception {
        byte[] data = bytes(
                0x08, 0x16,
                0x00, 0x02, 0x00, 0x00,
                0x16, 0x10, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00,
                0x02, 0x00,
                0x06, 0x00,
                'F', 'o', 'o', 0,
                '.', '?', 'A', 'V', 'F', 'o', 'o', '@', '@', 0
        );
        TypeData.ClassType cls = (TypeData.ClassType) TypeDataParser.parse(new ParseBuffer(data));
        assertEquals(TypeData.ClassKind.CLASS, cls.kind());
        assertEquals(2, cls.count());
        assertEquals(0x0200, cls.properties().value());
        assertEquals(new TypeIndex(0x1016), cls.fields());
        assertNull(cls.derivedFrom());
        assertNull(cls.vtableShape());
        assertEquals(6L, cls.size());
        assertEquals(RawString.of("Foo"), cls.name());
        assertEquals(RawString.of(".?AVFoo@@"), cls.uniqueName());
    }

    @Test
    void interface2() throws Exception {
        byte[] data = bytes(
                0x0b, 0x16,
                0x00, 0x00, 0x00, 0x00,
                0x16, 0x10, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00,
                0x00, 0x00,
                0x00, 0x00,
                'I', 'B', 'a', 'r', 0
        );
        TypeData.ClassType cls = (TypeData.ClassType) TypeDataParser.parse(new ParseBuffer(data));
        assertEquals(TypeData.ClassKind.INTERFACE, cls.kind());
        assertEquals(RawString.of("IBar"), cls.name());
        assertNull(cls.uniqueName());
    }

    @Test
    void union2() throws Exception {
        byte[] data = bytes(
                0x0a, 0x16,
                0x00, 0x02, 0x00, 0x00,
                0x16, 0x10, 0x00, 0x00,
                0x03, 0x00,
                0x08, 0x00,
                'U', 'n', 'i', 0,
                '.', '?', 'T', 'U', 'n', 'i', '@', '@', 0
        );
        TypeData.UnionType u = (TypeData.UnionType) TypeDataParser.parse(new ParseBuffer(data));
        assertEquals(3, u.count());
        assertEquals(0x0200, u.properties().value());
        assertEquals(new TypeIndex(0x1016), u.fields());
        assertEquals(8L, u.size());
        assertEquals(RawString.of("Uni"), u.name());
        assertEquals(RawString.of(".?TUni@@"), u.uniqueName());
    }
}
