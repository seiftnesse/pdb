package pl.seiftnesse.pdb.symbol;

import pl.seiftnesse.pdb.common.SymbolIndex;
import pl.seiftnesse.pdb.msf.Stream;

public final class SymbolTable {

    private final Stream stream;

    public SymbolTable(Stream stream) {
        this.stream = stream;
    }

    public SymbolIter iter() {
        return new SymbolIter(stream.parseBuffer());
    }

    public SymbolIter iterAt(SymbolIndex index) {
        SymbolIter it = iter();
        it.seek(index);
        return it;
    }
}
