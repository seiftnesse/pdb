package pl.seiftnesse.pdb.symbol;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.PdbIterator;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BinaryAnnotationsParseTest {

    private static byte[] bytes(int... values) {
        byte[] out = new byte[values.length];
        for (int i = 0; i < values.length; i++) out[i] = (byte) values[i];
        return out;
    }

    private static List<BinaryAnnotation> collect(byte[] data) throws Exception {
        BinaryAnnotations annotations = new BinaryAnnotations(data, 0, data.length);
        PdbIterator<BinaryAnnotation> iter = annotations.iter();
        List<BinaryAnnotation> result = new ArrayList<>();
        BinaryAnnotation a;
        while ((a = iter.next()) != null) result.add(a);
        return result;
    }

    @Test
    void firstFixture() throws Exception {
        byte[] data = bytes(
                0x0b, 0x03, 0x06, 0x0a, 0x03, 0x08, 0x06, 0x06, 0x03, 0x2d, 0x06, 0x08, 0x03, 0x07,
                0x0b, 0x72, 0x06, 0x06, 0x0c, 0x03, 0x07, 0x06, 0x0f, 0x0c, 0x06, 0x05, 0x00, 0x00);
        List<BinaryAnnotation> result = collect(data);
        assertEquals(12, result.size());
        assertEquals(new BinaryAnnotation.ChangeCodeOffsetAndLineOffset(3, 0), result.get(0));
        assertEquals(new BinaryAnnotation.ChangeLineOffset(5), result.get(1));
        assertEquals(new BinaryAnnotation.ChangeCodeOffset(8), result.get(2));
        assertEquals(new BinaryAnnotation.ChangeLineOffset(3), result.get(3));
        assertEquals(new BinaryAnnotation.ChangeCodeOffset(45), result.get(4));
        assertEquals(new BinaryAnnotation.ChangeLineOffset(4), result.get(5));
        assertEquals(new BinaryAnnotation.ChangeCodeOffset(7), result.get(6));
        assertEquals(new BinaryAnnotation.ChangeCodeOffsetAndLineOffset(2, -3), result.get(7));
        assertEquals(new BinaryAnnotation.ChangeLineOffset(3), result.get(8));
        assertEquals(new BinaryAnnotation.ChangeCodeLengthAndCodeOffset(3, 7), result.get(9));
        assertEquals(new BinaryAnnotation.ChangeLineOffset(-7), result.get(10));
        assertEquals(new BinaryAnnotation.ChangeCodeLengthAndCodeOffset(6, 5), result.get(11));
    }

    @Test
    void secondFixture() throws Exception {
        byte[] data = bytes(
                0x03, 0x50, 0x06, 0x0e, 0x03, 0x0c, 0x06, 0x04, 0x03, 0x32, 0x06, 0x06, 0x03, 0x54,
                0x0b, 0x23, 0x0b, 0x5c, 0x0b, 0x43, 0x0b, 0x2f, 0x06, 0x04, 0x0c, 0x2d, 0x09, 0x03,
                0x3b, 0x06, 0x1d, 0x0c, 0x05, 0x06, 0x00, 0x00);
        List<BinaryAnnotation> result = collect(data);
        assertEquals(16, result.size());
        assertEquals(new BinaryAnnotation.ChangeCodeOffset(80), result.get(0));
        assertEquals(new BinaryAnnotation.ChangeLineOffset(7), result.get(1));
        assertEquals(new BinaryAnnotation.ChangeCodeOffset(12), result.get(2));
        assertEquals(new BinaryAnnotation.ChangeLineOffset(2), result.get(3));
        assertEquals(new BinaryAnnotation.ChangeCodeOffset(50), result.get(4));
        assertEquals(new BinaryAnnotation.ChangeLineOffset(3), result.get(5));
        assertEquals(new BinaryAnnotation.ChangeCodeOffset(84), result.get(6));
        assertEquals(new BinaryAnnotation.ChangeCodeOffsetAndLineOffset(3, 1), result.get(7));
        assertEquals(new BinaryAnnotation.ChangeCodeOffsetAndLineOffset(12, -2), result.get(8));
        assertEquals(new BinaryAnnotation.ChangeCodeOffsetAndLineOffset(3, 2), result.get(9));
        assertEquals(new BinaryAnnotation.ChangeCodeOffsetAndLineOffset(15, 1), result.get(10));
        assertEquals(new BinaryAnnotation.ChangeLineOffset(2), result.get(11));
        assertEquals(new BinaryAnnotation.ChangeCodeLengthAndCodeOffset(45, 9), result.get(12));
        assertEquals(new BinaryAnnotation.ChangeCodeOffset(59), result.get(13));
        assertEquals(new BinaryAnnotation.ChangeLineOffset(-14), result.get(14));
        assertEquals(new BinaryAnnotation.ChangeCodeLengthAndCodeOffset(5, 6), result.get(15));
    }
}
