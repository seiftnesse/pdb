package pl.seiftnesse.pdb.common;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HashTest {

    private static int hashMod(String s, int m) {
        byte[] b = s.getBytes(StandardCharsets.UTF_8);
        return Hash.hashModU32(b, 0, b.length, m);
    }

    private static int hashMod(int[] bytes, int m) {
        byte[] b = new byte[bytes.length];
        for (int i = 0; i < bytes.length; i++) b[i] = (byte) bytes[i];
        return Hash.hashModU32(b, 0, b.length, m);
    }

    @Test
    void emptyString() {
        assertEquals(0x00000c09, hashMod("", 0x3_FFFF));
    }

    @Test
    void spaces() {
        assertEquals(0x00000c09, hashMod(" ", 0x3_FFFF));
        assertEquals(0x00000c09, hashMod("  ", 0x3_FFFF));
        assertEquals(0x00000c09, hashMod("   ", 0x3_FFFF));
        assertEquals(0x00000c09, hashMod("    ", 0x3_FFFF));
    }

    @Test
    void caseInsensitive() {
        assertEquals(0x00019fe2, hashMod("hello", 0x3_FFFF));
        assertEquals(0x00019fe2, hashMod("HELLO", 0x3_FFFF));
        assertEquals(0x0003c00b, hashMod("Hello, World", 0x3_FFFF));
        assertEquals(0x0003c00b, hashMod("hello, world", 0x3_FFFF));
    }

    @Test
    void realSymbolNames() {
        assertEquals(0x000068e2, hashMod("hello_world::main", 0x3_FFFF));
        assertEquals(0x0000b441, hashMod("std::vector<std::basic_string<wchar_t>>", 0x3_FFFF));
        assertEquals(0x000372ae, hashMod("__chkstk", 0x3_FFFF));
        assertEquals(0x0001143b, hashMod("WelsEmms", 0x3_FFFF));
    }

    @Test
    void singleAndMultiByteTails() {
        assertEquals(0x00000c0a, hashMod(new int[]{1}, 0x3_FFFF));
        assertEquals(0x00000e0a, hashMod(new int[]{1, 2}, 0x3_FFFF));
        assertEquals(0x00000e0b, hashMod(new int[]{1, 2, 3}, 0x3_FFFF));
        assertEquals(0x00038b6b, hashMod(new int[]{1, 2, 3, 4}, 0x3_FFFF));
        assertEquals(0x00038b70, hashMod(new int[]{1, 2, 3, 4, 5}, 0x3_FFFF));
        assertEquals(0x00038d70, hashMod(new int[]{1, 2, 3, 4, 5, 6}, 0x3_FFFF));
        assertEquals(0x00038d69, hashMod(new int[]{1, 2, 3, 4, 5, 6, 7}, 0x3_FFFF));
        assertEquals(0x00019789, hashMod(new int[]{1, 2, 3, 4, 5, 6, 7, 8}, 0x3_FFFF));
        assertEquals(0x00019790, hashMod(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9}, 0x3_FFFF));
        assertEquals(0x00019191, hashMod(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, 0x3_FFFF));
        assertEquals(0x0001918a, hashMod(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11}, 0x3_FFFF));
        assertEquals(0x000313ed, hashMod(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12}, 0x3_FFFF));
        assertEquals(0x000313f8, hashMod(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13}, 0x3_FFFF));
        assertEquals(0x000214eb, hashMod(new int[]{5, 6, 7, 8}, 0x3_FFFF));
    }
}
