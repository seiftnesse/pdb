package pl.seiftnesse.pdb.symbol;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.IdIndex;
import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;
import pl.seiftnesse.pdb.common.RawString;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CallGraphSymbolParseTest {

    private static byte[] bytes(int... values) {
        byte[] out = new byte[values.length];
        for (int i = 0; i < values.length; i++) out[i] = (byte) values[i];
        return out;
    }

    @Test
    void calleesWithInvocations() throws Exception {
        byte[] data = bytes(
                0x5a, 0x11,
                0x02, 0x00, 0x00, 0x00,
                0x01, 0x16, 0x00, 0x00,
                0x02, 0x16, 0x00, 0x00,
                0x05, 0x00, 0x00, 0x00,
                0x0a, 0x00, 0x00, 0x00
        );
        SymbolData.FunctionList fl = (SymbolData.FunctionList)
                SymbolDataParser.parse(data, 0, data.length);
        assertEquals(SymbolData.FunctionListKind.CALLEES, fl.kind());
        assertEquals(2, fl.functions().size());
        assertEquals(new IdIndex(0x1601), fl.functions().get(0));
        assertEquals(new IdIndex(0x1602), fl.functions().get(1));
        assertEquals(2, fl.invocations().size());
        assertEquals(Integer.valueOf(5), fl.invocations().get(0));
        assertEquals(Integer.valueOf(10), fl.invocations().get(1));
    }

    @Test
    void callersTruncatedInvocations() throws Exception {
        byte[] data = bytes(
                0x5b, 0x11,
                0x03, 0x00, 0x00, 0x00,
                0x10, 0x16, 0x00, 0x00,
                0x11, 0x16, 0x00, 0x00,
                0x12, 0x16, 0x00, 0x00,
                0x01, 0x00, 0x00, 0x00
        );
        SymbolData.FunctionList fl = (SymbolData.FunctionList)
                SymbolDataParser.parse(data, 0, data.length);
        assertEquals(SymbolData.FunctionListKind.CALLERS, fl.kind());
        assertEquals(3, fl.functions().size());
        assertEquals(1, fl.invocations().size());
        assertEquals(Integer.valueOf(1), fl.invocations().get(0));
    }

    @Test
    void inlineesNoInvocations() throws Exception {
        byte[] data = bytes(
                0x68, 0x11,
                0x02, 0x00, 0x00, 0x00,
                0x20, 0x16, 0x00, 0x00,
                0x21, 0x16, 0x00, 0x00
        );
        SymbolData.FunctionList fl = (SymbolData.FunctionList)
                SymbolDataParser.parse(data, 0, data.length);
        assertEquals(SymbolData.FunctionListKind.INLINEES, fl.kind());
        assertEquals(2, fl.functions().size());
        assertEquals(0, fl.invocations().size());
    }

    @Test
    void annotationStrings() throws Exception {
        byte[] data = bytes(
                0x19, 0x10,
                0x10, 0x00, 0x00, 0x00,
                0x01, 0x00,
                0x02, 0x00,
                'h', 'e', 'l', 'l', 'o', 0,
                'w', 'o', 'r', 'l', 'd', 0
        );
        SymbolData.Annotation a = (SymbolData.Annotation)
                SymbolDataParser.parse(data, 0, data.length);
        assertEquals(new PdbInternalSectionOffset(1, 0x10), a.offset());
        assertEquals(2, a.strings().size());
        assertEquals(RawString.of("hello"), a.strings().get(0));
        assertEquals(RawString.of("world"), a.strings().get(1));
    }

    @Test
    void pogoData() throws Exception {
        byte[] data = bytes(
                0x5c, 0x11,
                0x64, 0x00, 0x00, 0x00,
                0xe8, 0x03, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
                0x32, 0x00, 0x00, 0x00,
                0x28, 0x00, 0x00, 0x00
        );
        SymbolData.PogoData p = (SymbolData.PogoData)
                SymbolDataParser.parse(data, 0, data.length);
        assertEquals(100, p.invocations());
        assertEquals(1000L, p.dynamicInstructionCount());
        assertEquals(50, p.numberOfInstructions());
        assertEquals(40, p.staticInstructionCount());
    }
}
