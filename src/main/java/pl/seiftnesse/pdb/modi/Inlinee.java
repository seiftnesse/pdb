package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.common.IdIndex;
import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;
import pl.seiftnesse.pdb.symbol.SymbolData;

public final class Inlinee {

    private final InlineeSourceLine source;

    public Inlinee(InlineeSourceLine source) {
        this.source = source;
    }

    public IdIndex index() {
        return source.inlinee();
    }

    public InlineeSourceLine source() {
        return source;
    }

    public InlineeLineIterator lines(PdbInternalSectionOffset parentOffset, SymbolData.InlineSite inlineSite) {
        return new InlineeLineIterator(parentOffset, inlineSite, source);
    }
}
