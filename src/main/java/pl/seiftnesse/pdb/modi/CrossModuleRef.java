package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.common.ItemIndex;
import pl.seiftnesse.pdb.common.LocalIndex;

public record CrossModuleRef<I extends ItemIndex>(ModuleRef module, LocalIndex<I> local) {
}
