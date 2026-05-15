package pl.seiftnesse.pdb.common;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.PdbException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParseBufferTest {

    private static byte[] bytes(int... values) {
        byte[] out = new byte[values.length];
        for (int i = 0; i < values.length; i++) out[i] = (byte) values[i];
        return out;
    }

    @Test
    void parseU8() throws Exception {
        ParseBuffer buf = new ParseBuffer(bytes(1, 2, 3, 4));
        assertEquals(0, buf.position());

        assertEquals(1, buf.peekU8());
        assertEquals(1, buf.peekU8());
        assertEquals(1, buf.parseU8());
        assertEquals(3, buf.length());
        assertEquals(1, buf.position());

        assertEquals(2, buf.parseU8());
        assertEquals(3, buf.parseU8());
        assertEquals(4, buf.parseU8());
        assertEquals(0, buf.length());

        PdbException ex = assertThrows(PdbException.class, buf::parseU8);
        assertEquals(PdbException.Kind.UNEXPECTED_EOF, ex.kind());
    }

    @Test
    void parseU16() throws Exception {
        ParseBuffer buf = new ParseBuffer(bytes(1, 2, 3));
        assertEquals(0x0201, buf.peekU16());
        assertEquals(0x0201, buf.peekU16());

        assertEquals(0x0201, buf.parseU16());
        assertEquals(1, buf.length());
        assertEquals(2, buf.position());

        PdbException ex = assertThrows(PdbException.class, buf::parseU16);
        assertEquals(PdbException.Kind.UNEXPECTED_EOF, ex.kind());

        buf.take(1);
        ex = assertThrows(PdbException.class, buf::parseU16);
        assertEquals(PdbException.Kind.UNEXPECTED_EOF, ex.kind());
    }

    @Test
    void parseU32() throws Exception {
        ParseBuffer buf = new ParseBuffer(bytes(1, 2, 3, 4, 5, 6, 7));
        assertEquals(0x0403_0201, buf.parseU32());
        assertEquals(3, buf.length());
        assertEquals(4, buf.position());

        assertThrows(PdbException.class, buf::parseU32);
        buf.take(1);
        assertThrows(PdbException.class, buf::parseU32);
        buf.take(1);
        assertThrows(PdbException.class, buf::parseU32);
        buf.take(1);
        assertThrows(PdbException.class, buf::parseU32);
    }

    @Test
    void parseU64() throws Exception {
        ParseBuffer buf = new ParseBuffer(bytes(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15));
        assertEquals(0x0807_0605_0403_0201L, buf.parseU64());
        assertThrows(PdbException.class, buf::parseU64);
    }

    @Test
    void parseI32() throws Exception {
        ParseBuffer buf = new ParseBuffer(bytes(254, 255, 255, 255, 5, 6, 7));
        assertEquals(-2, buf.parseI32());
        assertEquals(3, buf.length());
        assertEquals(4, buf.position());
        assertThrows(PdbException.class, buf::parseU32);
    }

    @Test
    void parseCstring() throws Exception {
        ParseBuffer buf = new ParseBuffer(new byte[]{
                'h', 'e', 'l', 'l', 'o', 0, 'w', 'o', 'r', 'l', 'd', 0, 0, 1
        });
        RawString v = buf.parseCString();
        assertEquals(8, buf.length());
        assertEquals(6, buf.position());
        assertEquals("hello", v.toStringLossy());

        v = buf.parseCString();
        assertEquals(2, buf.length());
        assertEquals(12, buf.position());
        assertEquals("world", v.toStringLossy());

        v = buf.parseCString();
        assertEquals(1, buf.length());
        assertEquals("", v.toStringLossy());

        assertThrows(PdbException.class, buf::parseCString);
    }

    @Test
    void parseU8PascalString() throws Exception {
        ParseBuffer buf = new ParseBuffer(new byte[]{
                5, 'h', 'e', 'l', 'l', 'o', 5, 'w', 'o', 'r', 'l', 'd', 0, 1
        });
        RawString v = buf.parseU8PascalString();
        assertEquals(8, buf.length());
        assertEquals(6, buf.position());
        assertEquals("hello", v.toStringLossy());

        v = buf.parseU8PascalString();
        assertEquals(2, buf.length());
        assertEquals(12, buf.position());
        assertEquals("world", v.toStringLossy());

        v = buf.parseU8PascalString();
        assertEquals(1, buf.length());
        assertEquals("", v.toStringLossy());

        assertThrows(PdbException.class, buf::parseU8PascalString);
    }

    @Test
    void align() throws Exception {
        ParseBuffer buf = new ParseBuffer(bytes('1', '2', '3', '4'));
        buf.take(1);
        buf.align(4);
        assertEquals(4, buf.position());
        assertEquals(0, buf.length());

        buf = new ParseBuffer(bytes('1', '2', '3', '4'));
        buf.take(3);
        buf.align(4);
        assertEquals(4, buf.position());

        buf = new ParseBuffer(bytes('1', '2', '3', '4', '5'));
        buf.take(3);
        buf.align(4);
        assertEquals(4, buf.position());
        assertEquals(1, buf.length());

        ParseBuffer fail = new ParseBuffer(bytes('1', '2', '3'));
        fail.take(3);
        assertThrows(PdbException.class, () -> fail.align(4));
    }

    @Test
    void seek() {
        ParseBuffer buf = new ParseBuffer(bytes('h', 'e', 'l', 'l', 'o'));
        buf.seek(5);
        assertEquals(5, buf.position());
        buf.seek(2);
        assertEquals(2, buf.position());
        buf.seek(10);
        assertEquals(5, buf.position());
    }
}
