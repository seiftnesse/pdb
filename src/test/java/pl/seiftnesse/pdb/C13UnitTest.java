package pl.seiftnesse.pdb;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.FileIndex;
import pl.seiftnesse.pdb.common.IdIndex;
import pl.seiftnesse.pdb.common.LocalIndex;
import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;
import pl.seiftnesse.pdb.common.StringRef;
import pl.seiftnesse.pdb.common.SymbolIndex;
import pl.seiftnesse.pdb.common.TypeIndex;
import pl.seiftnesse.pdb.modi.CrossModuleExport;
import pl.seiftnesse.pdb.modi.CrossModuleExports;
import pl.seiftnesse.pdb.modi.CrossModuleImports;
import pl.seiftnesse.pdb.modi.CrossModuleRef;
import pl.seiftnesse.pdb.modi.Inlinee;
import pl.seiftnesse.pdb.modi.InlineeLineIterator;
import pl.seiftnesse.pdb.modi.InlineeSourceLine;
import pl.seiftnesse.pdb.modi.LineInfo;
import pl.seiftnesse.pdb.modi.LineInfoKind;
import pl.seiftnesse.pdb.modi.LineIterator;
import pl.seiftnesse.pdb.modi.LineProgram;
import pl.seiftnesse.pdb.modi.ModuleRef;
import pl.seiftnesse.pdb.symbol.BinaryAnnotations;
import pl.seiftnesse.pdb.symbol.SymbolData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class C13UnitTest {

    private static byte[] bytes(int... values) {
        byte[] out = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            out[i] = (byte) values[i];
        }
        return out;
    }

    private static void assertLineEquals(int section, int offset, Integer length,
                                         int fileIndex, int lineStart, int lineEnd,
                                         LineInfoKind kind, LineInfo actual) {
        assertEquals(section, actual.offset.section());
        assertEquals(offset, actual.offset.offset());
        assertEquals(length, actual.length);
        assertEquals(fileIndex, actual.fileIndex.value());
        assertEquals(lineStart, actual.lineStart);
        assertEquals(lineEnd, actual.lineEnd);
        assertNull(actual.columnStart);
        assertNull(actual.columnEnd);
        assertEquals(kind, actual.kind);
    }

    @Test
    void iterLines() throws Exception {
        byte[] data = bytes(
                244, 0, 0, 0, 24, 0, 0, 0, 169, 49, 0, 0, 16, 1, 115, 121, 2, 198, 45, 116, 88, 98,
                157, 13, 221, 82, 225, 34, 192, 51, 0, 0, 242, 0, 0, 0, 48, 0, 0, 0, 132, 160, 0, 0, 1,
                0, 0, 0, 12, 0, 0, 0, 0, 0, 0, 0, 3, 0, 0, 0, 36, 0, 0, 0, 0, 0, 0, 0, 22, 0, 0, 128,
                0, 0, 0, 0, 23, 0, 0, 128, 11, 0, 0, 0, 24, 0, 0, 128
        );
        LineProgram program = LineProgram.parse(data);
        List<LineInfo> lines = new ArrayList<>();
        LineIterator it = program.lines();
        LineInfo line;
        while ((line = it.next()) != null) lines.add(line);

        assertEquals(3, lines.size());
        assertLineEquals(0x1, 0xa084, 0,  0x0, 22, 22, LineInfoKind.STATEMENT, lines.get(0));
        assertLineEquals(0x1, 0xa084, 11, 0x0, 23, 23, LineInfoKind.STATEMENT, lines.get(1));
        assertLineEquals(0x1, 0xa08f, 1,  0x0, 24, 24, LineInfoKind.STATEMENT, lines.get(2));
    }

    @Test
    void linesForSymbol() throws Exception {
        byte[] data = bytes(
                244, 0, 0, 0, 24, 0, 0, 0, 169, 49, 0, 0, 16, 1, 115, 121, 2, 198, 45, 116, 88, 98,
                157, 13, 221, 82, 225, 34, 192, 51, 0, 0, 242, 0, 0, 0, 48, 0, 0, 0, 132, 160, 0, 0, 1,
                0, 0, 0, 12, 0, 0, 0, 0, 0, 0, 0, 3, 0, 0, 0, 36, 0, 0, 0, 0, 0, 0, 0, 22, 0, 0, 128,
                0, 0, 0, 0, 23, 0, 0, 128, 11, 0, 0, 0, 24, 0, 0, 128
        );
        LineProgram program = LineProgram.parse(data);
        LineInfo line = program.linesForSymbol(new PdbInternalSectionOffset(0x1, 0xa084)).next();
        assertNotNull(line);
        assertLineEquals(0x1, 0xa084, 0, 0x0, 22, 22, LineInfoKind.STATEMENT, line);
    }

    @Test
    void linesForSymbolAsm() throws Exception {
        byte[] data = bytes(
                244, 0, 0, 0, 96, 0, 0, 0, 177, 44, 0, 0, 16, 1, 148, 43, 19, 100, 121, 95, 165, 113,
                45, 169, 112, 53, 233, 149, 174, 133, 0, 0, 248, 44, 0, 0, 16, 1, 54, 176, 28, 14, 163,
                149, 3, 189, 0, 215, 91, 24, 204, 45, 117, 241, 0, 0, 59, 45, 0, 0, 16, 1, 191, 40,
                129, 240, 15, 71, 114, 239, 184, 146, 206, 88, 119, 218, 136, 139, 0, 0, 126, 45, 0, 0,
                16, 1, 175, 252, 248, 34, 196, 152, 31, 107, 144, 61, 83, 41, 122, 95, 140, 123, 0, 0,
                242, 0, 0, 0, 96, 0, 0, 0, 112, 137, 0, 0, 1, 0, 0, 0, 49, 0, 0, 0, 0, 0, 0, 0, 9, 0,
                0, 0, 84, 0, 0, 0, 16, 0, 0, 0, 45, 0, 0, 128, 16, 0, 0, 0, 47, 0, 0, 128, 23, 0, 0, 0,
                48, 0, 0, 128, 26, 0, 0, 0, 49, 0, 0, 128, 30, 0, 0, 0, 50, 0, 0, 128, 35, 0, 0, 0, 51,
                0, 0, 128, 38, 0, 0, 0, 52, 0, 0, 128, 40, 0, 0, 0, 62, 0, 0, 128, 44, 0, 0, 0, 66, 0,
                0, 128
        );
        LineProgram program = LineProgram.parse(data);
        LineInfo line = program.linesForSymbol(new PdbInternalSectionOffset(0x1, 0x8990)).next();
        assertNotNull(line);
        assertLineEquals(0x1, 0x8980, 0, 0x0, 45, 45, LineInfoKind.STATEMENT, line);
    }

    @Test
    void inlineeLinesWithExtraFiles() throws Exception {
        byte[] data = bytes(
                1, 0, 0, 0, 235, 102, 9, 0, 232, 37, 0, 0, 19, 0, 0, 0, 1, 0, 0, 0, 216, 26, 0, 0, 240,
                163, 7, 0, 176, 44, 0, 0, 120, 0, 0, 0, 1, 0, 0, 0, 120, 3, 0, 0
        );
        byte[] subsection = wrapInSubsection(0xf6, data);
        var iter = pl.seiftnesse.pdb.modi.InlineeIterator.parse(subsection);
        List<InlineeSourceLine> sources = new ArrayList<>();
        Inlinee i;
        while ((i = iter.next()) != null) sources.add(i.source());
        assertEquals(2, sources.size());
        assertEquals(new IdIndex(0x966EB), sources.get(0).inlinee());
        assertEquals(new FileIndex(0x25e8), sources.get(0).fileId());
        assertEquals(19, sources.get(0).line());
        assertEquals(4, sources.get(0).extraFiles().length);
        assertEquals(new IdIndex(0x7A3F0), sources.get(1).inlinee());
        assertEquals(new FileIndex(0x2cb0), sources.get(1).fileId());
        assertEquals(120, sources.get(1).line());
    }

    private static byte[] wrapInSubsection(int kind, byte[] payload) {
        byte[] out = new byte[8 + payload.length];
        out[0] = (byte) kind;
        out[4] = (byte) payload.length;
        out[5] = (byte) (payload.length >>> 8);
        out[6] = (byte) (payload.length >>> 16);
        out[7] = (byte) (payload.length >>> 24);
        System.arraycopy(payload, 0, out, 8, payload.length);
        return out;
    }

    @Test
    void inlineeLineIterator() throws Exception {
        SymbolData.InlineSite site = new SymbolData.InlineSite(
                new SymbolIndex(0x190),
                new SymbolIndex(0x1ec),
                new IdIndex(0x1180),
                null,
                new BinaryAnnotations(bytes(12, 2, 63, 12, 3, 9, 0, 0), 0, 8));
        InlineeSourceLine source = new InlineeSourceLine(
                new IdIndex(0x1180), new FileIndex(0x270), 341, new byte[0]);

        InlineeLineIterator iter = new Inlinee(source).lines(
                new PdbInternalSectionOffset(0x1, 0x120), site);

        List<LineInfo> lines = new ArrayList<>();
        LineInfo line;
        while ((line = iter.next()) != null) lines.add(line);
        assertEquals(2, lines.size());

        assertLineEquals(0x1, 0x015f, 2, 0x270, 341, 342, LineInfoKind.STATEMENT, lines.get(0));
        assertLineEquals(0x1, 0x0168, 3, 0x270, 341, 342, LineInfoKind.STATEMENT, lines.get(1));
    }

    @Test
    void inlineeLineLengthInferred() throws Exception {
        SymbolData.InlineSite site = new SymbolData.InlineSite(
                new SymbolIndex(0x03e5_14dc),
                new SymbolIndex(0x03e5_1bd0),
                new IdIndex(0xeb476),
                null,
                new BinaryAnnotations(bytes(6, 38, 3, 186, 32, 11, 71, 11, 36, 4, 5, 0), 0, 12));
        InlineeSourceLine source = new InlineeSourceLine(
                new IdIndex(0xeb476), new FileIndex(0x590), 499, new byte[0]);

        InlineeLineIterator iter = new Inlinee(source).lines(
                new PdbInternalSectionOffset(0x1, 0x0453_f100), site);
        List<LineInfo> lines = new ArrayList<>();
        LineInfo line;
        while ((line = iter.next()) != null) lines.add(line);
        assertEquals(3, lines.size());
        assertLineEquals(0x1, 0x0454_2b20, 7, 0x590, 518, 519, LineInfoKind.STATEMENT, lines.get(0));
        assertLineEquals(0x1, 0x0454_2b27, 4, 0x590, 520, 521, LineInfoKind.STATEMENT, lines.get(1));
        assertLineEquals(0x1, 0x0454_2b2b, 5, 0x590, 521, 522, LineInfoKind.STATEMENT, lines.get(2));
    }

    private static final byte[] CROSS_MODULE_IMPORT_DATA = bytes(
            189, 44, 0, 0, 14, 0, 0, 0,
            171, 19, 0, 128, 37, 20, 0, 128, 161, 19, 0, 128, 90, 20, 0, 128,
            159, 19, 0, 128, 55, 20, 0, 128, 109, 17, 0, 128, 238, 17, 0, 128,
            246, 19, 0, 128, 69, 20, 0, 128, 104, 19, 0, 128, 148, 20, 0, 128,
            195, 20, 0, 128, 219, 20, 0, 128,
            21, 222, 0, 0, 1, 0, 0, 0, 96, 22, 0, 128
    );

    @Test
    void resolveCrossModuleImport() throws Exception {
        byte[] payload = wrapInSubsection(0xf7, CROSS_MODULE_IMPORT_DATA);
        CrossModuleImports imports = CrossModuleImports.parse(payload);
        CrossModuleRef<IdIndex> ref = imports.resolveIdImport(new IdIndex(0x8000_000A));
        assertEquals(new ModuleRef(new StringRef(0x2CBD)), ref.module());
        assertEquals(new IdIndex(0x8000_1368), ref.local().inner());
    }

    @Test
    void resolveCrossModuleImport2() throws Exception {
        byte[] payload = wrapInSubsection(0xf7, CROSS_MODULE_IMPORT_DATA);
        CrossModuleImports imports = CrossModuleImports.parse(payload);
        CrossModuleRef<IdIndex> ref = imports.resolveIdImport(new IdIndex(0x8010_0000));
        assertEquals(new ModuleRef(new StringRef(0xDE15)), ref.module());
        assertEquals(new IdIndex(0x8000_1660), ref.local().inner());
    }

    private static final byte[] CROSS_MODULE_EXPORT_DATA = bytes(
            31, 16, 0, 0, 12, 16, 0, 0,
            32, 16, 0, 0, 79, 34, 0, 0,
            92, 17, 0, 128, 97, 17, 0, 0,
            109, 17, 0, 128, 98, 17, 0, 0
    );

    @Test
    void iterCrossModuleExports() throws Exception {
        byte[] payload = wrapInSubsection(0xf8, CROSS_MODULE_EXPORT_DATA);
        CrossModuleExports exports = CrossModuleExports.parse(payload);
        List<CrossModuleExport> list = new ArrayList<>();
        var it = exports.exports();
        CrossModuleExport ex;
        while ((ex = it.next()) != null) list.add(ex);
        assertEquals(4, list.size());
        assertEquals(new CrossModuleExport.TypeExport(
                new LocalIndex<>(new TypeIndex(0x101F)), new TypeIndex(0x100C)), list.get(0));
        assertEquals(new CrossModuleExport.TypeExport(
                new LocalIndex<>(new TypeIndex(0x1020)), new TypeIndex(0x224F)), list.get(1));
        assertEquals(new CrossModuleExport.IdExport(
                new LocalIndex<>(new IdIndex(0x8000_115C)), new IdIndex(0x1161)), list.get(2));
        assertEquals(new CrossModuleExport.IdExport(
                new LocalIndex<>(new IdIndex(0x8000_116D)), new IdIndex(0x1162)), list.get(3));
    }

    @Test
    void resolveCrossModuleRef() throws Exception {
        byte[] payload = wrapInSubsection(0xf8, CROSS_MODULE_EXPORT_DATA);
        CrossModuleExports exports = CrossModuleExports.parse(payload);
        assertEquals(new TypeIndex(0x100C),
                exports.resolveTypeImport(new LocalIndex<>(new TypeIndex(0x101F))));
        assertEquals(new IdIndex(0x1161),
                exports.resolveIdImport(new LocalIndex<>(new IdIndex(0x8000_115C))));
        assertNull(exports.resolveTypeImport(new LocalIndex<>(new TypeIndex(0xFEED))));
    }
}
