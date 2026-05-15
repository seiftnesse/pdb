package pl.seiftnesse.pdb.tpi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ItemIndex;
import pl.seiftnesse.pdb.common.ParseBuffer;

@FunctionalInterface
public interface ItemParser<I extends ItemIndex, D> {

    D parse(I index, ParseBuffer buf) throws PdbException;
}
