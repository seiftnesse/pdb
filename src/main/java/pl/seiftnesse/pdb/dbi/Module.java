package pl.seiftnesse.pdb.dbi;

import pl.seiftnesse.pdb.common.RawString;

public record Module(DbiModuleInfo info, RawString moduleName, RawString objectFileName) {

    public String moduleNameString() {
        return moduleName.toStringLossy();
    }

    public String objectFileNameString() {
        return objectFileName.toStringLossy();
    }
}
