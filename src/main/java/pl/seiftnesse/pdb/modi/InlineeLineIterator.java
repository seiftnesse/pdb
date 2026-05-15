package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.PdbIterator;
import pl.seiftnesse.pdb.common.FileIndex;
import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;
import pl.seiftnesse.pdb.symbol.BinaryAnnotation;
import pl.seiftnesse.pdb.symbol.SymbolData;

public final class InlineeLineIterator implements PdbIterator<LineInfo> {

    private final PdbIterator<BinaryAnnotation> annotations;
    private FileIndex fileIndex;
    private int codeOffsetBase;
    private int codeOffsetSection;
    private int codeOffsetValue;
    private Integer codeLength;
    private int line;
    private int lineLength;
    private Integer colStart;
    private Integer colEnd;
    private LineInfoKind lineKind;
    private LineInfo lastInfo;

    InlineeLineIterator(PdbInternalSectionOffset parentOffset,
                        SymbolData.InlineSite inlineSite,
                        InlineeSourceLine inlineeLine) {
        this.annotations = inlineSite.annotations().iter();
        this.fileIndex = inlineeLine.fileId();
        this.codeOffsetBase = 0;
        this.codeOffsetSection = parentOffset.section();
        this.codeOffsetValue = parentOffset.offset();
        this.codeLength = null;
        this.line = inlineeLine.line();
        this.lineLength = 1;
        this.colStart = null;
        this.colEnd = null;
        this.lineKind = LineInfoKind.STATEMENT;
        this.lastInfo = null;
    }

    private PdbInternalSectionOffset currentOffset() {
        return new PdbInternalSectionOffset(codeOffsetSection, codeOffsetValue);
    }

    @Override
    public LineInfo next() throws PdbException {
        BinaryAnnotation op;
        while ((op = annotations.next()) != null) {
            switch (op) {
                case BinaryAnnotation.CodeOffset c -> codeOffsetValue = c.value();
                case BinaryAnnotation.ChangeCodeOffsetBase c -> codeOffsetBase = c.value();
                case BinaryAnnotation.ChangeCodeOffset c -> codeOffsetValue += c.value();
                case BinaryAnnotation.ChangeCodeLength c -> {
                    if (lastInfo != null && lastInfo.length == null && lastInfo.kind == lineKind) {
                        lastInfo.length = c.value();
                    }
                    codeOffsetValue += c.value();
                }
                case BinaryAnnotation.ChangeFile c -> fileIndex = c.value();
                case BinaryAnnotation.ChangeLineOffset c -> line = (int) ((long) line + c.value());
                case BinaryAnnotation.ChangeLineEndDelta c -> lineLength = c.value();
                case BinaryAnnotation.ChangeRangeKind c -> lineKind = switch (c.value()) {
                    case 0 -> LineInfoKind.EXPRESSION;
                    case 1 -> LineInfoKind.STATEMENT;
                    default -> lineKind;
                };
                case BinaryAnnotation.ChangeColumnStart c -> colStart = c.value();
                case BinaryAnnotation.ChangeColumnEndDelta c -> {
                    if (colEnd != null) {
                        colEnd = (int) ((long) colEnd + c.value());
                    }
                }
                case BinaryAnnotation.ChangeCodeOffsetAndLineOffset c -> {
                    codeOffsetValue += c.codeOffset();
                    line = (int) ((long) line + c.lineOffset());
                }
                case BinaryAnnotation.ChangeCodeLengthAndCodeOffset c -> {
                    codeLength = c.codeLength();
                    codeOffsetValue += c.codeOffset();
                }
                case BinaryAnnotation.ChangeColumnEnd c -> colEnd = c.value();
            }

            if (!op.emitsLineInfo()) continue;

            PdbInternalSectionOffset lineOffset = new PdbInternalSectionOffset(
                    codeOffsetSection, codeOffsetValue + codeOffsetBase);
            if (lastInfo != null && lastInfo.length == null && lastInfo.kind == lineKind) {
                lastInfo.length = lineOffset.offset() - lastInfo.offset.offset();
            }

            LineInfo info = new LineInfo(lineOffset, codeLength, fileIndex,
                    line, line + lineLength, colStart, colEnd, lineKind);
            codeLength = null;

            LineInfo prev = lastInfo;
            lastInfo = info;
            if (prev != null) return prev;
        }

        LineInfo tail = lastInfo;
        lastInfo = null;
        return tail;
    }
}
