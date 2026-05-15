package pl.seiftnesse.pdb.dbi;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.StreamIndex;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DbiExtraStreamsTest {

    @Test
    void shortReadsYieldNoneAndAlignment() throws Exception {
        byte[] data = new byte[]{
                (byte) 0xFF, (byte) 0xFF, 0x01, 0x02, 0x03, 0x04,
                (byte) 0xFF, (byte) 0xFF, 0x05, 0x06
        };
        DbiExtraStreams es = DbiExtraStreams.parse(new ParseBuffer(data));
        assertEquals(StreamIndex.none(), es.fpo());
        assertEquals(new StreamIndex(0x0201), es.exception());
        assertEquals(new StreamIndex(0x0403), es.fixup());
        assertEquals(StreamIndex.none(), es.omapToSrc());
        assertEquals(new StreamIndex(0x0605), es.omapFromSrc());
        assertEquals(StreamIndex.none(), es.sectionHeaders());
        assertEquals(StreamIndex.none(), es.tokenRidMap());
        assertEquals(StreamIndex.none(), es.originalSectionHeaders());
    }
}
