package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.common.FileIndex;
import pl.seiftnesse.pdb.common.IdIndex;

public record InlineeSourceLine(IdIndex inlinee, FileIndex fileId, int line, byte[] extraFiles) {
}
