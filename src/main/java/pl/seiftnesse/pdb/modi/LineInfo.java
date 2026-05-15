package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.common.FileIndex;
import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;

public final class LineInfo {

    public PdbInternalSectionOffset offset;
    public Integer length;
    public FileIndex fileIndex;
    public int lineStart;
    public int lineEnd;
    public Integer columnStart;
    public Integer columnEnd;
    public LineInfoKind kind;

    public LineInfo(PdbInternalSectionOffset offset, Integer length, FileIndex fileIndex,
                    int lineStart, int lineEnd, Integer columnStart, Integer columnEnd,
                    LineInfoKind kind) {
        this.offset = offset;
        this.length = length;
        this.fileIndex = fileIndex;
        this.lineStart = lineStart;
        this.lineEnd = lineEnd;
        this.columnStart = columnStart;
        this.columnEnd = columnEnd;
        this.kind = kind;
    }

    public void setEnd(PdbInternalSectionOffset endOffset) {
        if (this.offset.section() != endOffset.section()) return;
        if (Integer.compareUnsigned(this.offset.offset(), endOffset.offset()) <= 0) {
            int length = endOffset.offset() - this.offset.offset();
            if (this.length == null || this.length > length) {
                this.length = length;
            }
        }
    }
}
