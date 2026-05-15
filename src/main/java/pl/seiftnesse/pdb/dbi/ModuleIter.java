package pl.seiftnesse.pdb.dbi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.PdbIterator;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.RawString;

public final class ModuleIter implements PdbIterator<Module> {

    private final ParseBuffer buf;

    public ModuleIter(ParseBuffer buf) {
        this.buf = buf;
    }

    @Override
    public Module next() throws PdbException {
        if (buf.isEmpty()) return null;
        DbiModuleInfo info = DbiModuleInfo.parse(buf);
        RawString moduleName = buf.parseCString();
        RawString objectFile = buf.parseCString();
        buf.align(4);
        return new Module(info, moduleName, objectFile);
    }
}
