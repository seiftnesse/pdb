package pl.seiftnesse.pdb.msf;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.source.SourceSlice;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PageListTest {

    @Test
    void pushCoalescesSequential() {
        PageList list = new PageList(4096);
        list.push(0);
        list.push(1);
        assertArrayEquals(new SourceSlice[]{new SourceSlice(0, 8192)}, list.sourceSlices());
        assertEquals(8192, list.totalBytes());

        list.push(4);
        list.push(5);
        assertArrayEquals(new SourceSlice[]{
                new SourceSlice(0, 8192), new SourceSlice(16384, 8192)
        }, list.sourceSlices());
        assertEquals(16384, list.totalBytes());

        list.push(2);
        assertArrayEquals(new SourceSlice[]{
                new SourceSlice(0, 8192), new SourceSlice(16384, 8192), new SourceSlice(8192, 4096)
        }, list.sourceSlices());

        list.push(2);
        assertArrayEquals(new SourceSlice[]{
                new SourceSlice(0, 8192), new SourceSlice(16384, 8192),
                new SourceSlice(8192, 4096), new SourceSlice(8192, 4096)
        }, list.sourceSlices());
    }

    @Test
    void truncate() {
        PageList list = new PageList(4096);
        list.push(0); list.push(1); list.push(4); list.push(5); list.push(2); list.push(2);
        assertEquals(24576, list.totalBytes());

        list.truncate(25000);
        assertEquals(24576, list.totalBytes());

        list = new PageList(4096);
        list.push(0); list.push(1); list.push(4); list.push(5); list.push(2); list.push(2);
        list.truncate(24000);
        assertEquals(24000, list.totalBytes());

        list = new PageList(4096);
        list.push(0); list.push(1); list.push(4); list.push(5); list.push(2); list.push(2);
        list.truncate(10000);
        assertArrayEquals(new SourceSlice[]{
                new SourceSlice(0, 8192), new SourceSlice(16384, 1808)
        }, list.sourceSlices());

        list.truncate(12000);
        assertEquals(10000, list.totalBytes());

        list.truncate(0);
        assertEquals(0, list.sourceSlices().length);
        assertEquals(0, list.totalBytes());
    }

    @Test
    void pushAfterTruncatePanics() {
        PageList list = new PageList(4096);
        list.push(5);
        list.truncate(2000);
        assertThrows(IllegalStateException.class, () -> list.push(6));
    }

    @Test
    void pushOverflow() {
        PageList list = new PageList(4096);
        list.push(Integer.MAX_VALUE);
        list.push(Integer.MAX_VALUE);
    }
}
