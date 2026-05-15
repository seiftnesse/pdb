package pl.seiftnesse.pdb;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;
import pl.seiftnesse.pdb.common.Rva;
import pl.seiftnesse.pdb.omap.AddressMap;
import pl.seiftnesse.pdb.pe.ImageSectionHeader;
import pl.seiftnesse.pdb.source.FileSource;
import pl.seiftnesse.pdb.symbol.Symbol;
import pl.seiftnesse.pdb.symbol.SymbolData;
import pl.seiftnesse.pdb.symbol.SymbolIter;

import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PeIntegrationTest {

    private static Path pdbPath() {
        return Path.of("src", "test", "resources", "foo.pdb");
    }

    private static Path exePath() {
        return Path.of("src", "test", "resources", "foo.exe");
    }

    @Test
    void pdbSectionsMatchExeSections() throws Exception {
        List<PeSection> peSections = readPeSections(exePath());
        try (Pdb pdb = Pdb.open(new FileSource(pdbPath()))) {
            List<ImageSectionHeader> pdbSections = pdb.sections();
            assertNotNull(pdbSections);
            assertEquals(peSections.size(), pdbSections.size(),
                    "section count must match between PE and PDB");

            for (int i = 0; i < peSections.size(); i++) {
                PeSection pe = peSections.get(i);
                ImageSectionHeader pdbSec = pdbSections.get(i);
                assertEquals(pe.name, pdbSec.nameAsString(), "section name");
                assertEquals(pe.virtualAddress, pdbSec.virtualAddress(), "virtual_address for " + pe.name);
                assertEquals(pe.virtualSize, pdbSec.virtualSize(), "virtual_size for " + pe.name);
                assertEquals(pe.sizeOfRawData, pdbSec.sizeOfRawData(), "size_of_raw_data for " + pe.name);
                assertEquals(pe.characteristics, pdbSec.characteristics().value(), "characteristics for " + pe.name);
            }
        }
    }

    @Test
    void publicFunctionRvasFallInsidePeSections() throws Exception {
        List<PeSection> exeSections = readPeSections(exePath());
        try (Pdb pdb = Pdb.open(new FileSource(pdbPath()))) {
            AddressMap addressMap = pdb.addressMap();
            SymbolIter it = pdb.globalSymbols().iter();

            int checked = 0;
            int withinSection = 0;
            Symbol s;
            while ((s = it.next()) != null) {
                SymbolData data;
                try {
                    data = s.parse();
                } catch (PdbException ignored) {
                    continue;
                }
                if (!(data instanceof SymbolData.PublicSymbol pub) || !pub.function()) continue;

                Rva rva = addressMap.pdbInternalSectionOffsetToRva(pub.offset());
                if (rva == null) continue;
                checked++;

                int address = rva.value();
                for (PeSection sec : exeSections) {
                    long start = sec.virtualAddress & 0xFFFF_FFFFL;
                    long end = start + (sec.virtualSize & 0xFFFF_FFFFL);
                    if (Long.compareUnsigned(address & 0xFFFF_FFFFL, start) >= 0
                            && Long.compareUnsigned(address & 0xFFFF_FFFFL, end) < 0) {
                        withinSection++;
                        break;
                    }
                }
            }

            assertTrue(checked > 100, "expected many public functions, got " + checked);
            assertTrue(withinSection * 100L / checked >= 95,
                    "expected >=95% of public function RVAs to fall inside a PE section, got "
                            + (withinSection * 100.0 / checked) + "% (" + withinSection + "/" + checked + ")");
        }
    }

    private record PeSection(String name, int virtualSize, int virtualAddress,
                             int sizeOfRawData, int characteristics) {}

    private static List<PeSection> readPeSections(Path path) throws Exception {
        byte[] data = Files.readAllBytes(path);
        ByteBuffer buf = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);

        if (buf.get(0) != 'M' || buf.get(1) != 'Z') {
            throw new IllegalStateException("not a PE file");
        }
        int peOffset = buf.getInt(0x3C);
        if (buf.get(peOffset) != 'P' || buf.get(peOffset + 1) != 'E'
                || buf.get(peOffset + 2) != 0 || buf.get(peOffset + 3) != 0) {
            throw new IllegalStateException("PE signature missing");
        }

        int coffStart = peOffset + 4;
        int numberOfSections = buf.getShort(coffStart + 2) & 0xFFFF;
        int sizeOfOptionalHeader = buf.getShort(coffStart + 16) & 0xFFFF;
        int sectionTableStart = coffStart + 20 + sizeOfOptionalHeader;

        List<PeSection> sections = new ArrayList<>(numberOfSections);
        for (int i = 0; i < numberOfSections; i++) {
            int base = sectionTableStart + i * 40;
            byte[] nameBytes = new byte[8];
            buf.position(base);
            buf.get(nameBytes);
            int end = 0;
            while (end < 8 && nameBytes[end] != 0) end++;
            String name = new String(nameBytes, 0, end, java.nio.charset.StandardCharsets.UTF_8);
            int virtualSize = buf.getInt(base + 8);
            int virtualAddress = buf.getInt(base + 12);
            int sizeOfRawData = buf.getInt(base + 16);
            int characteristics = buf.getInt(base + 36);
            sections.add(new PeSection(name, virtualSize, virtualAddress, sizeOfRawData, characteristics));
        }
        return sections;
    }
}
