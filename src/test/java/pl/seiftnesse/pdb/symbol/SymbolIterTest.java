package pl.seiftnesse.pdb.symbol;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.SymbolIndex;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SymbolIterTest {

    private static SymbolIter createIter() {
        byte[] data = new byte[]{
                0x00, 0x00, 0x00, 0x00,
                0x02, 0x00, 0x4e, 0x11,
                0x02, 0x00, 0x06, 0x00
        };
        ParseBuffer buf = new ParseBuffer(data);
        buf.seek(4);
        return new SymbolIter(buf);
    }

    @Test
    void iterate() throws Exception {
        SymbolIter it = createIter();
        List<Symbol> symbols = new ArrayList<>();
        Symbol s;
        while ((s = it.next()) != null) symbols.add(s);
        assertEquals(2, symbols.size());
        assertEquals(new SymbolIndex(0x4), symbols.get(0).index());
        assertEquals(0x114e, symbols.get(0).rawKind());
        assertEquals(new SymbolIndex(0x8), symbols.get(1).index());
        assertEquals(0x0006, symbols.get(1).rawKind());
    }

    @Test
    void seek() throws Exception {
        SymbolIter it = createIter();
        it.seek(new SymbolIndex(0x8));
        Symbol s = it.next();
        assertEquals(new SymbolIndex(0x8), s.index());
        assertEquals(0x0006, s.rawKind());
    }

    @Test
    void skipTo() throws Exception {
        SymbolIter it = createIter();
        Symbol s = it.skipTo(new SymbolIndex(0x8));
        assertEquals(new SymbolIndex(0x8), s.index());
        assertEquals(0x0006, s.rawKind());
    }
}
