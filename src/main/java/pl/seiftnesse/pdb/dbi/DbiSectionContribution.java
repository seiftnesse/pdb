package pl.seiftnesse.pdb.dbi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;
import pl.seiftnesse.pdb.pe.SectionCharacteristics;

public record DbiSectionContribution(
        PdbInternalSectionOffset offset,
        int size,
        SectionCharacteristics characteristics,
        int module,
        int dataCrc,
        int relocCrc
) {

    public static DbiSectionContribution parse(ParseBuffer buf) throws PdbException {
        int section = buf.parseU16();
        buf.parseU16();
        int off = buf.parseU32();
        int size = buf.parseU32();
        SectionCharacteristics ch = new SectionCharacteristics(buf.parseU32());
        int module = buf.parseU16();
        buf.parseU16();
        int dataCrc = buf.parseU32();
        int relocCrc = buf.parseU32();
        return new DbiSectionContribution(
                new PdbInternalSectionOffset(section, off),
                size, ch, module, dataCrc, relocCrc);
    }
}
