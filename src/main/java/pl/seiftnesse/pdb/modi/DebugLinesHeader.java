package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;

record DebugLinesHeader(PdbInternalSectionOffset offset, int flags, int codeSize) {

    boolean hasColumns() {
        return (flags & ModiConstants.CV_LINES_HAVE_COLUMNS) != 0;
    }
}
