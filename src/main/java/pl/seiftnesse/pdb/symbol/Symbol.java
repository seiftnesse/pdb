package pl.seiftnesse.pdb.symbol;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.SymbolIndex;

import java.util.Set;

import static pl.seiftnesse.pdb.symbol.SymbolKindConstants.*;

public record Symbol(SymbolIndex index, byte[] data, int offset, int length) {

    public int rawKind() {
        if (length < 2) return 0;
        return (data[offset] & 0xFF) | ((data[offset + 1] & 0xFF) << 8);
    }

    public byte[] rawBytes() {
        byte[] copy = new byte[length];
        System.arraycopy(data, offset, copy, 0, length);
        return copy;
    }

    public SymbolData parse() throws PdbException {
        return SymbolDataParser.parse(data, offset, length);
    }

    private static final Set<Integer> SCOPE_STARTERS = Set.of(
            S_GPROC16, S_GPROC32, S_GPROC32_ST, S_LPROC16, S_LPROC32, S_LPROC32_ST,
            S_LPROC32_DPC, S_LPROC32_DPC_ID, S_GPROC32_ID,
            S_BLOCK16, S_BLOCK32, S_BLOCK32_ST,
            S_WITH16, S_WITH32, S_WITH32_ST,
            S_THUNK16, S_THUNK32, S_THUNK32_ST,
            S_SEPCODE,
            S_GMANPROC, S_GMANPROC_ST, S_LMANPROC, S_LMANPROC_ST,
            S_INLINESITE, S_INLINESITE2);

    public boolean startsScope() {
        return SCOPE_STARTERS.contains(rawKind());
    }

    public boolean endsScope() {
        int k = rawKind();
        return k == S_END || k == S_PROC_ID_END || k == S_INLINESITE_END;
    }
}
