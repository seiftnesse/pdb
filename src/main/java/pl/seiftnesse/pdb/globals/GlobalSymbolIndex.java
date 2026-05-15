package pl.seiftnesse.pdb.globals;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.RawString;
import pl.seiftnesse.pdb.symbol.Symbol;
import pl.seiftnesse.pdb.symbol.SymbolData;
import pl.seiftnesse.pdb.symbol.SymbolTable;

import java.util.ArrayList;
import java.util.List;

public final class GlobalSymbolIndex {

    private final NameTable nameTable;
    private final SymbolTable gss;

    public GlobalSymbolIndex(NameTable nameTable, SymbolTable gss) {
        this.nameTable = nameTable;
        this.gss = gss;
    }

    public NameTable nameTable() { return nameTable; }

    public Symbol findSymbol(String name) throws PdbException {
        RawString needle = RawString.of(name);
        return findSymbol(needle);
    }

    public Symbol findSymbol(RawString name) throws PdbException {
        NameTable.HashRecord[] records = nameTable.recordsForName(name);
        byte[] needleBytes = name.asBytes();
        for (NameTable.HashRecord rec : records) {
            if (rec.symbolOffsetPlusOne() <= 0) continue;
            int symOff = rec.symbolOffsetPlusOne() - 1;
            Symbol sym = gss.findAt(symOff);
            if (sym == null) continue;
            SymbolData data;
            try {
                data = sym.parse();
            } catch (PdbException ignored) {
                continue;
            }
            RawString symName = data.name();
            if (symName != null && symName.equalsIgnoreAsciiCase(needleBytes)) {
                return sym;
            }
        }
        return null;
    }

    public List<Symbol> findAll(String name) throws PdbException {
        RawString needle = RawString.of(name);
        return findAll(needle);
    }

    public List<Symbol> findAll(RawString name) throws PdbException {
        NameTable.HashRecord[] records = nameTable.recordsForName(name);
        byte[] needleBytes = name.asBytes();
        List<Symbol> matches = new ArrayList<>();
        for (NameTable.HashRecord rec : records) {
            if (rec.symbolOffsetPlusOne() <= 0) continue;
            int symOff = rec.symbolOffsetPlusOne() - 1;
            Symbol sym = gss.findAt(symOff);
            if (sym == null) continue;
            SymbolData data;
            try {
                data = sym.parse();
            } catch (PdbException ignored) {
                continue;
            }
            RawString symName = data.name();
            if (symName != null && symName.equalsIgnoreAsciiCase(needleBytes)) {
                matches.add(sym);
            }
        }
        return matches;
    }
}
