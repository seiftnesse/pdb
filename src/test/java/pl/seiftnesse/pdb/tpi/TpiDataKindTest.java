package pl.seiftnesse.pdb.tpi;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.RawString;
import pl.seiftnesse.pdb.common.TypeIndex;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TpiDataKindTest {

    @Test
    void kind1609() throws Exception {
        byte[] data = new byte[]{
                9, 22, 0, 2, 0, 0, 22, 16, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                2, 0, 6, 0, 'H', '_', 's', 'i', 'z', 'e', 0,
                '.', '?', 'A', 'U', 'H', '_', 's', 'i', 'z', 'e', '@', '@', 0
        };
        TypeData td = TypeDataParser.parse(new ParseBuffer(data));
        TypeData.ClassType cls = (TypeData.ClassType) td;
        assertEquals(TypeData.ClassKind.STRUCT, cls.kind());
        assertEquals(2, cls.count());
        assertEquals(512, cls.properties().value());
        assertEquals(new TypeIndex(0x1016), cls.fields());
        assertEquals(6L, cls.size());
        assertEquals(RawString.of("H_size"), cls.name());
        assertEquals(RawString.of(".?AUH_size@@"), cls.uniqueName());
    }
}
