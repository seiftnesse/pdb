package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.FileIndex;
import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class LineProgram {

    private final DebugFileChecksumsSubsection fileChecksums;
    private final List<DebugLinesSubsection> lineSections;

    private LineProgram(DebugFileChecksumsSubsection fileChecksums,
                        List<DebugLinesSubsection> lineSections) {
        this.fileChecksums = fileChecksums;
        this.lineSections = lineSections;
    }

    public static LineProgram parse(byte[] data) throws PdbException {
        return parse(data, 0, data.length);
    }

    public static LineProgram parse(byte[] data, int offset, int length) throws PdbException {
        DebugFileChecksumsSubsection checksums = DebugFileChecksumsSubsection.EMPTY;
        List<DebugLinesSubsection> sections = new ArrayList<>();

        DebugSubsectionIterator iter = new DebugSubsectionIterator(data, offset, length);
        DebugSubsection sub;
        while ((sub = iter.next()) != null) {
            switch (sub.kind()) {
                case FILE_CHECKSUMS ->
                        checksums = new DebugFileChecksumsSubsection(sub.data(), sub.offset(), sub.length());
                case LINES ->
                        sections.add(DebugLinesSubsection.parse(sub.data(), sub.offset(), sub.length()));
                default -> { }
            }
        }

        sections.sort(Comparator
                .<DebugLinesSubsection>comparingInt(s -> s.header.offset().section() & 0xFFFF)
                .thenComparing((a, b) -> Integer.compareUnsigned(
                        a.header.offset().offset(), b.header.offset().offset())));

        return new LineProgram(checksums, sections);
    }

    public LineIterator lines() {
        return new LineIterator(lineSections.iterator(), DebugLinesBlockIterator.EMPTY);
    }

    public LineIterator linesForSymbol(PdbInternalSectionOffset offset) {
        int idx = binarySearchSection(offset);
        DebugLinesSubsection section;
        if (idx < 0) {
            int ins = -idx - 1;
            if (ins == 0) return LineIterator.empty();
            section = lineSections.get(ins - 1);
        } else {
            section = lineSections.get(idx);
        }
        if (section.header.offset().section() != offset.section()) {
            return LineIterator.empty();
        }
        return new LineIterator(List.<DebugLinesSubsection>of().iterator(), section.blocks());
    }

    private int binarySearchSection(PdbInternalSectionOffset key) {
        int lo = 0;
        int hi = lineSections.size() - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            DebugLinesSubsection s = lineSections.get(mid);
            int cmp = Integer.compare(s.header.offset().section(), key.section());
            if (cmp == 0) {
                cmp = Integer.compareUnsigned(s.header.offset().offset(), key.offset());
            }
            if (cmp < 0) lo = mid + 1;
            else if (cmp > 0) hi = mid - 1;
            else return mid;
        }
        return -(lo + 1);
    }

    public FileIterator files() {
        try {
            return new FileIterator(fileChecksums.entries());
        } catch (PdbException e) {
            return FileIterator.empty();
        }
    }

    public FileInfo getFileInfo(FileIndex index) throws PdbException {
        var iter = fileChecksums.entriesAtOffset(index);
        var entry = iter.next();
        if (entry == null) {
            throw PdbException.invalidFileChecksumOffset(index.value());
        }
        return new FileInfo(entry.name(), entry.checksum());
    }
}
