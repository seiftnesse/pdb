package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.SymbolIndex;
import pl.seiftnesse.pdb.dbi.Module;
import pl.seiftnesse.pdb.msf.Stream;
import pl.seiftnesse.pdb.symbol.SymbolIter;

public final class ModuleInfo {

    private final Stream stream;
    private final int symbolsSize;
    private final int linesSize;
    private final boolean isC13;

    private ModuleInfo(Stream stream, int symbolsSize, int linesSize, boolean isC13) {
        this.stream = stream;
        this.symbolsSize = symbolsSize;
        this.linesSize = linesSize;
        this.isC13 = isC13;
    }

    public static ModuleInfo parse(Stream stream, Module module) {
        int symbolsSize = module.info().symbolsSize();
        boolean useC11 = module.info().linesSize() > 0;
        int linesSize = useC11 ? module.info().linesSize() : module.info().c13LinesSize();
        return new ModuleInfo(stream, symbolsSize, linesSize, !useC11);
    }

    public SymbolIter symbols() throws PdbException {
        ParseBuffer buf = stream.parseBuffer();
        buf.truncate(symbolsSize);
        if (symbolsSize > 0) {
            int sig = buf.parseU32();
            if (sig != ModiConstants.CV_SIGNATURE_C13) {
                throw PdbException.unimplemented("Unsupported symbol data format");
            }
        }
        return new SymbolIter(buf);
    }

    public SymbolIter symbolsAt(SymbolIndex index) throws PdbException {
        SymbolIter iter = symbols();
        iter.seek(index);
        return iter;
    }

    private byte[] linesBackingData() {
        return stream.asBytes();
    }

    public LineProgram lineProgram() throws PdbException {
        if (!isC13) {
            throw PdbException.unimplemented("C11 line programs");
        }
        return LineProgram.parse(linesBackingData(), symbolsSize, linesSize);
    }

    public InlineeIterator inlinees() throws PdbException {
        if (!isC13) return InlineeIterator.empty();
        return InlineeIterator.parse(linesBackingData(), symbolsSize, linesSize);
    }

    public CrossModuleExports exports() throws PdbException {
        if (!isC13) return CrossModuleExports.empty();
        return CrossModuleExports.parse(linesBackingData(), symbolsSize, linesSize);
    }

    public CrossModuleImports imports() throws PdbException {
        if (!isC13) return CrossModuleImports.empty();
        return CrossModuleImports.parse(linesBackingData(), symbolsSize, linesSize);
    }

    public boolean isC13() {
        return isC13;
    }

    public int linesSize() {
        return linesSize;
    }
}
