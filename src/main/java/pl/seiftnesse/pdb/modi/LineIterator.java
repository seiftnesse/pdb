package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.PdbIterator;
import pl.seiftnesse.pdb.common.FileIndex;
import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;

import java.util.Iterator;
import java.util.List;

public final class LineIterator implements PdbIterator<LineInfo> {

    private final Iterator<DebugLinesSubsection> sections;
    private DebugLinesBlockIterator blocks;
    private DebugLinesIterator lines;
    private DebugColumnsIterator columns;
    private LineInfo lastInfo;

    LineIterator(Iterator<DebugLinesSubsection> sections,
                 DebugLinesBlockIterator blocks) {
        this.sections = sections;
        this.blocks = blocks;
        this.lines = DebugLinesIterator.EMPTY;
        this.columns = DebugColumnsIterator.EMPTY;
        this.lastInfo = null;
    }

    public static LineIterator empty() {
        return new LineIterator(List.<DebugLinesSubsection>of().iterator(), DebugLinesBlockIterator.EMPTY);
    }

    @Override
    public LineInfo next() throws PdbException {
        while (true) {
            LineEntry entry = lines.next();
            if (entry != null) {
                DebugColumnsIterator.Entry columnEntry = columns.next();
                if (!(entry instanceof LineEntry.Number numberEntry)) continue;

                DebugLinesHeader sectionHeader = blocks.sectionHeader;
                DebugLinesBlockHeader blockHeader = lines.block;

                PdbInternalSectionOffset offset = new PdbInternalSectionOffset(
                        sectionHeader.offset().section(),
                        sectionHeader.offset().offset() + numberEntry.offset());

                LineInfo lineInfo = new LineInfo(
                        offset,
                        null,
                        new FileIndex(blockHeader.fileIndex()),
                        numberEntry.startLine(),
                        numberEntry.endLine(),
                        columnEntry == null ? null : columnEntry.startColumn(),
                        columnEntry == null ? null : columnEntry.endColumn(),
                        numberEntry.kind());

                LineInfo prev = lastInfo;
                lastInfo = lineInfo;
                if (prev == null) continue;
                prev.setEnd(offset);
                return prev;
            }

            DebugLinesBlock block = blocks.next();
            if (block != null) {
                lines = block.lines();
                columns = block.columns();
                continue;
            }

            if (lastInfo != null) {
                DebugLinesHeader sectionHeader = blocks.sectionHeader;
                if (sectionHeader != null) {
                    lastInfo.setEnd(new PdbInternalSectionOffset(
                            sectionHeader.offset().section(),
                            sectionHeader.offset().offset() + sectionHeader.codeSize()));
                }
            }

            if (sections.hasNext()) {
                DebugLinesSubsection nextSection = sections.next();
                blocks = nextSection.blocks();
                continue;
            }

            LineInfo tail = lastInfo;
            lastInfo = null;
            return tail;
        }
    }
}
