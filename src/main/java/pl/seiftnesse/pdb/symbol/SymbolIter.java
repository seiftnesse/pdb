package pl.seiftnesse.pdb.symbol;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.PdbIterator;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.SymbolIndex;

import static pl.seiftnesse.pdb.symbol.SymbolKindConstants.S_ALIGN;
import static pl.seiftnesse.pdb.symbol.SymbolKindConstants.S_SKIP;

public final class SymbolIter implements PdbIterator<Symbol> {

    private final ParseBuffer buf;

    public SymbolIter(ParseBuffer buf) {
        this.buf = buf;
    }

    public void seek(SymbolIndex index) {
        buf.seek(index.value());
    }

    public Symbol skipTo(SymbolIndex index) throws PdbException {
        seek(index);
        return next();
    }

    @Override
    public Symbol next() throws PdbException {
        while (!buf.isEmpty()) {
            int index = buf.position();
            int length = buf.parseU16();
            if (length < 2) {
                throw PdbException.symbolTooShort();
            }
            int offset = buf.takeOffset(length);
            Symbol symbol = new Symbol(new SymbolIndex(index), buf.backingData(), offset, length);
            int kind = symbol.rawKind();
            if (kind == S_ALIGN || kind == S_SKIP) continue;
            return symbol;
        }
        return null;
    }
}
