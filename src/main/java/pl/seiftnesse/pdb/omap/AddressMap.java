package pl.seiftnesse.pdb.omap;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.PdbIterator;
import pl.seiftnesse.pdb.common.PdbInternalRva;
import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;
import pl.seiftnesse.pdb.common.Rva;
import pl.seiftnesse.pdb.common.SectionOffset;
import pl.seiftnesse.pdb.pe.ImageSectionHeader;

import java.util.List;

public final class AddressMap {

    private final List<ImageSectionHeader> originalSections;
    private final List<ImageSectionHeader> transformedSections;
    private final OmapTable originalToTransformed;
    private final OmapTable transformedToOriginal;

    public AddressMap(List<ImageSectionHeader> originalSections,
                      List<ImageSectionHeader> transformedSections,
                      OmapTable originalToTransformed,
                      OmapTable transformedToOriginal) {
        this.originalSections = originalSections;
        this.transformedSections = transformedSections;
        this.originalToTransformed = originalToTransformed;
        this.transformedToOriginal = transformedToOriginal;
    }

    public List<ImageSectionHeader> originalSections() { return originalSections; }
    public List<ImageSectionHeader> transformedSections() { return transformedSections; }
    public OmapTable originalToTransformed() { return originalToTransformed; }
    public OmapTable transformedToOriginal() { return transformedToOriginal; }

    public Rva pdbInternalRvaToRva(PdbInternalRva rva) {
        if (originalToTransformed != null) {
            Integer t = originalToTransformed.lookup(rva.value());
            return t == null ? null : new Rva(t);
        }
        return new Rva(rva.value());
    }

    public PdbInternalRva rvaToInternalRva(Rva rva) {
        if (transformedToOriginal != null) {
            Integer t = transformedToOriginal.lookup(rva.value());
            return t == null ? null : new PdbInternalRva(t);
        }
        return new PdbInternalRva(rva.value());
    }

    public Rva sectionOffsetToRva(SectionOffset off) {
        List<ImageSectionHeader> sections = transformedSections != null ? transformedSections : originalSections;
        Integer va = getVirtualAddress(sections, off.section(), off.offset());
        return va == null ? null : new Rva(va);
    }

    public PdbInternalRva pdbInternalSectionOffsetToInternalRva(PdbInternalSectionOffset off) {
        Integer va = getVirtualAddress(originalSections, off.section(), off.offset());
        return va == null ? null : new PdbInternalRva(va);
    }

    public Rva pdbInternalSectionOffsetToRva(PdbInternalSectionOffset off) {
        PdbInternalRva ir = pdbInternalSectionOffsetToInternalRva(off);
        return ir == null ? null : pdbInternalRvaToRva(ir);
    }

    public PdbIterator<RvaRange> rvaRanges(PdbInternalRvaRange range) {
        RangeIter base = originalToTransformed != null
                ? originalToTransformed.lookupRange(range.start().value(), range.end().value())
                : RangeIter.identity(range.start().value(), range.end().value());
        return new RvaRangeIter(base);
    }

    public PdbIterator<PdbInternalRvaRange> internalRvaRanges(RvaRange range) {
        RangeIter base = transformedToOriginal != null
                ? transformedToOriginal.lookupRange(range.start().value(), range.end().value())
                : RangeIter.identity(range.start().value(), range.end().value());
        return new PdbInternalRvaRangeIter(base);
    }

    private record RvaRangeIter(RangeIter inner) implements PdbIterator<RvaRange> {
        @Override
        public RvaRange next() throws PdbException {
            RawRange r = inner.next();
            return r == null ? null : new RvaRange(new Rva(r.start()), new Rva(r.end()));
        }
    }

    private record PdbInternalRvaRangeIter(RangeIter inner) implements PdbIterator<PdbInternalRvaRange> {
        @Override
        public PdbInternalRvaRange next() throws PdbException {
            RawRange r = inner.next();
            return r == null ? null
                    : new PdbInternalRvaRange(new PdbInternalRva(r.start()), new PdbInternalRva(r.end()));
        }
    }

    public SectionOffset rvaToSectionOffset(Rva rva) {
        List<ImageSectionHeader> sections = transformedSections != null ? transformedSections : originalSections;
        return getSectionOffset(sections, rva.value());
    }

    private static Integer getVirtualAddress(List<ImageSectionHeader> sections, int section, int offset) {
        int idx = section - 1;
        if (idx < 0 || idx >= sections.size()) return null;
        return sections.get(idx).virtualAddress() + offset;
    }

    private static SectionOffset getSectionOffset(List<ImageSectionHeader> sections, int address) {
        for (int i = 0; i < sections.size(); i++) {
            ImageSectionHeader s = sections.get(i);
            if (Integer.compareUnsigned(s.virtualAddress(), address) > 0) break;
            int sectionEnd = s.virtualAddress() + s.sizeOfRawData();
            if (Integer.compareUnsigned(address, sectionEnd) < 0) {
                return new SectionOffset(i + 1, address - s.virtualAddress());
            }
        }
        return null;
    }
}
