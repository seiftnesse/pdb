package pl.seiftnesse.pdb;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.Rva;
import pl.seiftnesse.pdb.dbi.DebugInformation;
import pl.seiftnesse.pdb.dbi.Module;
import pl.seiftnesse.pdb.dbi.ModuleIter;
import pl.seiftnesse.pdb.modi.FileInfo;
import pl.seiftnesse.pdb.modi.LineInfo;
import pl.seiftnesse.pdb.modi.LineIterator;
import pl.seiftnesse.pdb.modi.LineProgram;
import pl.seiftnesse.pdb.modi.ModuleInfo;
import pl.seiftnesse.pdb.omap.AddressMap;
import pl.seiftnesse.pdb.strings.StringTable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class PdbLinesTest {

    @Test
    void moduleLines() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            AddressMap addressMap = pdb.addressMap();
            StringTable stringTable = pdb.stringTable();

            DebugInformation dbi = pdb.debugInformation();
            ModuleIter modules = dbi.modules();
            Module module = modules.next();
            assertNotNull(module);
            ModuleInfo info = pdb.moduleInfo(module);
            assertNotNull(info);

            LineProgram lp = info.lineProgram();
            LineIterator lines = lp.lines();
            LineInfo line = lines.next();
            assertNotNull(line);

            Rva rva = addressMap.pdbInternalSectionOffsetToRva(line.offset);
            assertNotNull(rva);
            FileInfo file = lp.getFileInfo(line.fileIndex);
            String fileName = stringTable.get(file.name()).toStringLossy();

            assertEquals(29, line.lineStart);
            assertNull(line.columnStart);
            assertEquals(new Rva(0x64f0), rva);
            assertEquals("c:\\users\\user\\desktop\\self\\foo.cpp", fileName);
        }
    }
}
