package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.common.IdIndex;
import pl.seiftnesse.pdb.common.LocalIndex;
import pl.seiftnesse.pdb.common.TypeIndex;

public sealed interface CrossModuleExport {
    record TypeExport(LocalIndex<TypeIndex> local, TypeIndex global) implements CrossModuleExport {}
    record IdExport(LocalIndex<IdIndex> local, IdIndex global) implements CrossModuleExport {}
}
