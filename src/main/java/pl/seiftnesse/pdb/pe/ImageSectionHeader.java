package pl.seiftnesse.pdb.pe;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ParseBuffer;

import java.nio.charset.StandardCharsets;

public record ImageSectionHeader(
        byte[] name,
        int virtualSize,
        int virtualAddress,
        int sizeOfRawData,
        int pointerToRawData,
        int pointerToRelocations,
        int pointerToLineNumbers,
        int numberOfRelocations,
        int numberOfLineNumbers,
        SectionCharacteristics characteristics
) {

    public static ImageSectionHeader parse(ParseBuffer buf) throws PdbException {
        byte[] name = buf.take(8);
        int virtualSize = buf.parseU32();
        int virtualAddress = buf.parseU32();
        int sizeOfRawData = buf.parseU32();
        int pointerToRawData = buf.parseU32();
        int pointerToRelocations = buf.parseU32();
        int pointerToLineNumbers = buf.parseU32();
        int numberOfRelocations = buf.parseU16();
        int numberOfLineNumbers = buf.parseU16();
        SectionCharacteristics ch = new SectionCharacteristics(buf.parseU32());
        return new ImageSectionHeader(name, virtualSize, virtualAddress, sizeOfRawData,
                pointerToRawData, pointerToRelocations, pointerToLineNumbers,
                numberOfRelocations, numberOfLineNumbers, ch);
    }

    public String nameAsString() {
        int end = 0;
        while (end < name.length && name[end] != 0) end++;
        return new String(name, 0, end, StandardCharsets.UTF_8);
    }
}
