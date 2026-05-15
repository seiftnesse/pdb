package pl.seiftnesse.pdb.symbol;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.IdIndex;
import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;
import pl.seiftnesse.pdb.common.RawString;
import pl.seiftnesse.pdb.common.Register;
import pl.seiftnesse.pdb.common.SymbolIndex;
import pl.seiftnesse.pdb.common.TypeIndex;
import pl.seiftnesse.pdb.common.Variant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SymbolKindParseTest {

    private static byte[] bytes(int... values) {
        byte[] out = new byte[values.length];
        for (int i = 0; i < values.length; i++) out[i] = (byte) values[i];
        return out;
    }

    private static SymbolData parse(byte[] data) throws Exception {
        return SymbolDataParser.parse(data, 0, data.length);
    }

    @Test
    void kind0006() throws Exception {
        SymbolData d = parse(bytes(6, 0));
        assertInstanceOf(SymbolData.ScopeEnd.class, d);
    }

    @Test
    void kind1101_objName() throws Exception {
        SymbolData d = parse(bytes(1, 17, 0, 0, 0, 0, 42, 32, 67, 73, 76, 32, 42, 0));
        SymbolData.ObjName o = (SymbolData.ObjName) d;
        assertEquals(0, o.signature());
        assertEquals(RawString.of("* CIL *"), o.name());
    }

    @Test
    void kind1102_thunkPcode() throws Exception {
        byte[] data = bytes(
                2, 17, 0, 0, 0, 0, 108, 22, 0, 0, 0, 0, 0, 0, 140, 11, 0, 0, 1, 0, 9, 0, 3,
                91, 116, 104, 117, 110, 107, 93, 58, 68, 101, 114, 105, 118, 101, 100, 58, 58, 70,
                117, 110, 99, 49, 96, 97, 100, 106, 117, 115, 116, 111, 114, 123, 56, 125, 39, 0,
                0, 0, 0);
        SymbolData.Thunk t = (SymbolData.Thunk) parse(data);
        assertEquals(null, t.parent());
        assertEquals(new SymbolIndex(0x166c), t.end());
        assertEquals(null, t.next());
        assertEquals(new PdbInternalSectionOffset(0x1, 0xb8c), t.offset());
        assertEquals(9, t.len());
        assertInstanceOf(SymbolData.ThunkKind.PCode.class, t.kind());
        assertEquals(RawString.of("[thunk]:Derived::Func1`adjustor{8}'"), t.name());
    }

    @Test
    void kind1105_label() throws Exception {
        byte[] data = bytes(
                5, 17, 224, 95, 151, 0, 1, 0, 0, 100, 97, 118, 49, 100, 95, 119, 95, 97, 118, 103,
                95, 115, 115, 115, 101, 51, 0, 0, 0, 0);
        SymbolData.Label l = (SymbolData.Label) parse(data);
        assertEquals(new PdbInternalSectionOffset(1, 0x0097_5fe0), l.offset());
        assertEquals(RawString.of("dav1d_w_avg_ssse3"), l.name());
    }

    @Test
    void kind1106_register() throws Exception {
        SymbolData.RegisterVariable r = (SymbolData.RegisterVariable) parse(bytes(
                6, 17, 120, 34, 0, 0, 18, 0, 116, 104, 105, 115, 0, 0));
        assertEquals(new TypeIndex(8824), r.typeIndex());
        assertEquals(new Register(18), r.register());
        assertEquals(RawString.of("this"), r.name());
    }

    @Test
    void kind110e_publicFunction() throws Exception {
        byte[] data = bytes(
                14, 17, 2, 0, 0, 0, 192, 85, 0, 0, 1, 0, 95, 95, 108, 111, 99, 97, 108, 95, 115,
                116, 100, 105, 111, 95, 112, 114, 105, 110, 116, 102, 95, 111, 112, 116, 105, 111,
                110, 115, 0, 0);
        SymbolData.PublicSymbol p = (SymbolData.PublicSymbol) parse(data);
        assertEquals(false, p.code());
        assertTrue(p.function());
        assertEquals(false, p.managed());
        assertEquals(false, p.msil());
        assertEquals(new PdbInternalSectionOffset(1, 21952), p.offset());
        assertEquals(RawString.of("__local_stdio_printf_options"), p.name());
    }

    @Test
    void kind1111_regrel() throws Exception {
        byte[] data = bytes(
                17, 17, 12, 0, 0, 0, 48, 16, 0, 0, 22, 0, 109, 97, 120, 105, 109, 117, 109, 95, 99,
                111, 117, 110, 116, 0);
        SymbolData.RegisterRelative r = (SymbolData.RegisterRelative) parse(data);
        assertEquals(12, r.offset());
        assertEquals(new TypeIndex(0x1030), r.typeIndex());
        assertEquals(new Register(22), r.register());
        assertEquals(RawString.of("maximum_count"), r.name());
    }

    @Test
    void kind1124_usingNamespace() throws Exception {
        SymbolData.UsingNamespace n = (SymbolData.UsingNamespace) parse(bytes(36, 17, 115, 116, 100, 0));
        assertEquals(RawString.of("std"), n.name());
    }

    @Test
    void kind1125_procRef() throws Exception {
        byte[] data = bytes(
                37, 17, 0, 0, 0, 0, 108, 0, 0, 0, 1, 0, 66, 97, 122, 58, 58, 102, 95, 112, 117,
                98, 108, 105, 99, 0);
        SymbolData.ProcedureReference p = (SymbolData.ProcedureReference) parse(data);
        assertTrue(p.global());
        assertEquals(0, p.sumName());
        assertEquals(new SymbolIndex(108), p.symbolIndex());
        assertEquals(Integer.valueOf(0), p.module());
        assertEquals(RawString.of("Baz::f_public"), p.name());
    }

    @Test
    void kind1108_udt() throws Exception {
        SymbolData.UserDefinedType u = (SymbolData.UserDefinedType) parse(bytes(
                8, 17, 112, 6, 0, 0, 118, 97, 95, 108, 105, 115, 116, 0));
        assertEquals(new TypeIndex(1648), u.typeIndex());
        assertEquals(RawString.of("va_list"), u.name());
    }

    @Test
    void kind1107_constant() throws Exception {
        byte[] data = bytes(
                7, 17, 201, 18, 0, 0, 1, 0, 95, 95, 73, 83, 65, 95, 65, 86, 65, 73, 76, 65, 66, 76,
                69, 95, 83, 83, 69, 50, 0, 0);
        SymbolData.Constant c = (SymbolData.Constant) parse(data);
        assertEquals(false, c.managed());
        assertEquals(new TypeIndex(4809), c.typeIndex());
        assertEquals(new Variant.U16(1), c.value());
        assertEquals(RawString.of("__ISA_AVAILABLE_SSE2"), c.name());
    }

    @Test
    void kind110d_gdata() throws Exception {
        byte[] data = bytes(
                13, 17, 116, 0, 0, 0, 16, 0, 0, 0, 3, 0, 95, 95, 105, 115, 97, 95, 97, 118, 97,
                105, 108, 97, 98, 108, 101, 0, 0, 0);
        SymbolData.DataSymbol d = (SymbolData.DataSymbol) parse(data);
        assertTrue(d.global());
        assertEquals(false, d.managed());
        assertEquals(new TypeIndex(116), d.typeIndex());
        assertEquals(new PdbInternalSectionOffset(3, 16), d.offset());
        assertEquals(RawString.of("__isa_available"), d.name());
    }

    @Test
    void kind110c_ldata() throws Exception {
        byte[] data = bytes(
                12, 17, 32, 0, 0, 0, 240, 36, 1, 0, 2, 0, 36, 120, 100, 97, 116, 97, 115, 121, 109,
                0);
        SymbolData.DataSymbol d = (SymbolData.DataSymbol) parse(data);
        assertEquals(false, d.global());
        assertEquals(false, d.managed());
        assertEquals(new TypeIndex(32), d.typeIndex());
        assertEquals(new PdbInternalSectionOffset(2, 74992), d.offset());
        assertEquals(RawString.of("$xdatasym"), d.name());
    }

    @Test
    void kind1127_lprocRef() throws Exception {
        byte[] data = bytes(
                39, 17, 0, 0, 0, 0, 128, 4, 0, 0, 182, 0, 99, 97, 112, 116, 117, 114, 101, 95, 99,
                117, 114, 114, 101, 110, 116, 95, 99, 111, 110, 116, 101, 120, 116, 0, 0, 0);
        SymbolData.ProcedureReference p = (SymbolData.ProcedureReference) parse(data);
        assertEquals(false, p.global());
        assertEquals(0, p.sumName());
        assertEquals(new SymbolIndex(1152), p.symbolIndex());
        assertEquals(Integer.valueOf(181), p.module());
        assertEquals(RawString.of("capture_current_context"), p.name());
    }

    @Test
    void kind112c_trampoline() throws Exception {
        byte[] data = bytes(44, 17, 0, 0, 5, 0, 5, 0, 0, 0, 32, 124, 0, 0, 2, 0, 2, 0);
        SymbolData.Trampoline t = (SymbolData.Trampoline) parse(data);
        assertEquals(SymbolData.TrampolineType.INCREMENTAL, t.trampType());
        assertEquals(5, t.size());
        assertEquals(new PdbInternalSectionOffset(2, 5), t.thunk());
        assertEquals(new PdbInternalSectionOffset(2, 0x7c20), t.target());
    }

    @Test
    void kind1110_gproc32() throws Exception {
        byte[] data = bytes(
                16, 17, 0, 0, 0, 0, 48, 2, 0, 0, 0, 0, 0, 0, 6, 0, 0, 0, 5, 0, 0, 0, 5, 0, 0, 0, 7,
                16, 0, 0, 64, 85, 0, 0, 1, 0, 0, 66, 97, 122, 58, 58, 102, 95, 112, 114, 111, 116,
                101, 99, 116, 101, 100, 0);
        SymbolData.Procedure p = (SymbolData.Procedure) parse(data);
        assertTrue(p.global());
        assertEquals(false, p.dpc());
        assertEquals(null, p.parent());
        assertEquals(new SymbolIndex(560), p.end());
        assertEquals(null, p.next());
        assertEquals(6, p.len());
        assertEquals(5, p.dbgStartOffset());
        assertEquals(5, p.dbgEndOffset());
        assertEquals(new TypeIndex(4103), p.typeIndex());
        assertEquals(new PdbInternalSectionOffset(1, 21824), p.offset());
        assertEquals(RawString.of("Baz::f_protected"), p.name());
    }

    @Test
    void kind1103_block() throws Exception {
        byte[] data = bytes(
                3, 17, 244, 149, 9, 0, 40, 151, 9, 0, 135, 1, 0, 0, 108, 191, 184, 2, 1, 0, 0, 0);
        SymbolData.Block b = (SymbolData.Block) parse(data);
        assertEquals(new SymbolIndex(0x0009_95f4), b.parent());
        assertEquals(new SymbolIndex(0x0009_9728), b.end());
        assertEquals(391, b.len());
        assertEquals(new PdbInternalSectionOffset(1, 0x02b8_bf6c), b.offset());
        assertEquals(RawString.of(""), b.name());
    }

    @Test
    void kind110f_lproc32() throws Exception {
        byte[] data = bytes(
                15, 17, 0, 0, 0, 0, 156, 1, 0, 0, 0, 0, 0, 0, 18, 0, 0, 0, 4, 0, 0, 0, 9, 0, 0, 0,
                128, 16, 0, 0, 196, 87, 0, 0, 1, 0, 128, 95, 95, 115, 99, 114, 116, 95, 99, 111,
                109, 109, 111, 110, 95, 109, 97, 105, 110, 0, 0, 0);
        SymbolData.Procedure p = (SymbolData.Procedure) parse(data);
        assertEquals(false, p.global());
        assertEquals(false, p.dpc());
        assertEquals(new SymbolIndex(412), p.end());
        assertEquals(18, p.len());
        assertEquals(4, p.dbgStartOffset());
        assertEquals(9, p.dbgEndOffset());
        assertEquals(new TypeIndex(4224), p.typeIndex());
        assertEquals(new PdbInternalSectionOffset(1, 22468), p.offset());
        assertTrue(p.flags().optdbginfo());
        assertEquals(RawString.of("__scrt_common_main"), p.name());
    }

    @Test
    void kind1116_compile2() throws Exception {
        byte[] data = bytes(
                22, 17, 7, 0, 0, 0, 3, 0, 0, 0, 0, 0, 0, 0, 14, 0, 10, 0, 115, 98, 77, 105, 99,
                114, 111, 115, 111, 102, 116, 32, 40, 82, 41, 32, 76, 73, 78, 75, 0, 0, 0, 0);
        SymbolData.CompileFlagsSymbol c = (SymbolData.CompileFlagsSymbol) parse(data);
        assertEquals(SourceLanguage.LINK, c.language());
        assertEquals(CpuType.INTEL_80386, c.cpuType());
        assertEquals(0, c.frontendVersion().major());
        assertEquals(14, c.backendVersion().major());
        assertEquals(10, c.backendVersion().minor());
        assertEquals(25203, c.backendVersion().build());
        assertEquals(null, c.backendVersion().qfe());
        assertEquals(RawString.of("Microsoft (R) LINK"), c.versionString());
    }

    @Test
    void kind1132_sepCode() throws Exception {
        byte[] data = bytes(
                50, 17, 0, 0, 0, 0, 108, 0, 0, 0, 88, 0, 0, 0, 0, 0, 0, 0, 196, 252, 10, 0, 56, 67,
                0, 0, 1, 0, 1, 0);
        SymbolData.SeparatedCode s = (SymbolData.SeparatedCode) parse(data);
        assertEquals(new SymbolIndex(0), s.parent());
        assertEquals(new SymbolIndex(0x6c), s.end());
        assertEquals(88, s.len());
        assertEquals(new PdbInternalSectionOffset(1, 0xafcc4), s.offset());
        assertEquals(new PdbInternalSectionOffset(1, 0x4338), s.parentOffset());
    }

    @Test
    void kind113c_compile3() throws Exception {
        byte[] data = bytes(
                60, 17, 1, 36, 2, 0, 7, 0, 19, 0, 13, 0, 6, 102, 0, 0, 19, 0, 13, 0, 6, 102, 0, 0,
                77, 105, 99, 114, 111, 115, 111, 102, 116, 32, 40, 82, 41, 32, 79, 112, 116, 105,
                109, 105, 122, 105, 110, 103, 32, 67, 111, 109, 112, 105, 108, 101, 114, 0);
        SymbolData.CompileFlagsSymbol c = (SymbolData.CompileFlagsSymbol) parse(data);
        assertEquals(SourceLanguage.CPP, c.language());
        assertTrue(c.flags().linkTimeCodegen());
        assertTrue(c.flags().securityChecks());
        assertTrue(c.flags().sdl());
        assertEquals(CpuType.PENTIUM_3, c.cpuType());
        assertEquals(Integer.valueOf(0), c.frontendVersion().qfe());
        assertEquals(19, c.frontendVersion().major());
        assertEquals(13, c.frontendVersion().minor());
        assertEquals(26118, c.frontendVersion().build());
        assertEquals(Integer.valueOf(0), c.backendVersion().qfe());
        assertEquals(RawString.of("Microsoft (R) Optimizing Compiler"), c.versionString());
    }

    @Test
    void kind113e_local() throws Exception {
        SymbolData.Local l = (SymbolData.Local) parse(bytes(
                62, 17, 193, 19, 0, 0, 1, 0, 116, 104, 105, 115, 0, 0));
        assertEquals(new TypeIndex(5057), l.typeIndex());
        assertTrue(l.flags().isparam());
        assertEquals(RawString.of("this"), l.name());
    }

    @Test
    void kind114c_buildInfo() throws Exception {
        SymbolData.BuildInfo b = (SymbolData.BuildInfo) parse(bytes(76, 17, 95, 17, 0, 0));
        assertEquals(new IdIndex(0x115F), b.id());
    }

    @Test
    void kind114d_inlineSite() throws Exception {
        SymbolData.InlineSite s = (SymbolData.InlineSite) parse(bytes(
                77, 17, 144, 1, 0, 0, 208, 1, 0, 0, 121, 17, 0, 0, 12, 6, 3, 0));
        assertEquals(new SymbolIndex(0x0190), s.parent());
        assertEquals(new SymbolIndex(0x01d0), s.end());
        assertEquals(new IdIndex(4473), s.inlinee());
        assertEquals(null, s.invocations());
    }

    @Test
    void kind114e_inlineSiteEnd() throws Exception {
        SymbolData d = parse(bytes(78, 17));
        assertInstanceOf(SymbolData.InlineSiteEnd.class, d);
    }
}
