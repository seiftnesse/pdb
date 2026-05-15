package pl.seiftnesse.pdb.pdbi;

import pl.seiftnesse.pdb.common.RawString;
import pl.seiftnesse.pdb.common.StreamIndex;

public record StreamName(RawString name, StreamIndex streamId) {
}
