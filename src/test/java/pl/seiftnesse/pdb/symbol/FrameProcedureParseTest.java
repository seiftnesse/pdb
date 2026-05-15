package pl.seiftnesse.pdb.symbol;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FrameProcedureParseTest {

    private static byte[] bytes(int... values) {
        byte[] out = new byte[values.length];
        for (int i = 0; i < values.length; i++) out[i] = (byte) values[i];
        return out;
    }

    @Test
    void frameProcMinimal() throws Exception {
        byte[] data = bytes(
                0x12, 0x10,
                0x40, 0x00, 0x00, 0x00,
                0x10, 0x00, 0x00, 0x00,
                0x30, 0x00, 0x00, 0x00,
                0x20, 0x00, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00,
                0x00, 0x00,
                0x00, 0x00,
                0x00, 0x00, 0x00, 0x00
        );
        SymbolData.FrameProcedure fp = (SymbolData.FrameProcedure)
                SymbolDataParser.parse(data, 0, data.length);
        assertEquals(0x40, fp.frameSize());
        assertEquals(0x10, fp.padSize());
        assertEquals(0x30, fp.padOffset());
        assertEquals(0x20, fp.saveRegsSize());
        assertEquals(0, fp.exceptionHandlerOffset());
        assertEquals(0, fp.exceptionHandlerSection());
        assertEquals(0, fp.flags().value());
        assertFalse(fp.flags().hasAlloca());
        assertFalse(fp.flags().securityChecks());
    }

    @Test
    void frameProcWithFlags() throws Exception {
        byte[] data = bytes(
                0x12, 0x10,
                0x80, 0x00, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00,
                0x10, 0x00, 0x00, 0x00,
                0x00, 0x10, 0x00, 0x00,
                0x03, 0x00,
                0x00, 0x00,
                0x51, 0x01, 0x00, 0x00
        );
        SymbolData.FrameProcedure fp = (SymbolData.FrameProcedure)
                SymbolDataParser.parse(data, 0, data.length);
        assertEquals(0x80, fp.frameSize());
        assertEquals(0x1000, fp.exceptionHandlerOffset());
        assertEquals(3, fp.exceptionHandlerSection());
        assertEquals(0x151, fp.flags().value());
        assertTrue(fp.flags().hasAlloca());
        assertTrue(fp.flags().hasExceptionHandling());
        assertTrue(fp.flags().securityChecks());
        assertFalse(fp.flags().naked());
    }
}
