package pl.seiftnesse.pdb.symbol;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.IdIndex;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;
import pl.seiftnesse.pdb.common.RawString;
import pl.seiftnesse.pdb.common.Register;
import pl.seiftnesse.pdb.common.SymbolIndex;
import pl.seiftnesse.pdb.common.TypeIndex;
import pl.seiftnesse.pdb.common.Variant;

import java.util.ArrayList;
import java.util.List;

import static pl.seiftnesse.pdb.symbol.SymbolKindConstants.*;

public final class SymbolDataParser {

    private SymbolDataParser() {}

    public static SymbolData parse(byte[] data, int offset, int length) throws PdbException {
        ParseBuffer buf = new ParseBuffer(data, offset, length);
        int kind = buf.parseU16();

        return switch (kind) {
            case S_END -> new SymbolData.ScopeEnd();
            case S_INLINESITE_END -> new SymbolData.InlineSiteEnd();
            case S_PROC_ID_END -> new SymbolData.ProcedureEnd();

            case S_OBJNAME, S_OBJNAME_ST -> new SymbolData.ObjName(buf.parseU32(), parseSymbolName(buf, kind));

            case S_REGISTER, S_REGISTER_ST -> new SymbolData.RegisterVariable(
                    new TypeIndex(buf.parseU32()),
                    new Register(buf.parseU16()),
                    parseSymbolName(buf, kind));

            case S_CONSTANT, S_CONSTANT_ST, S_MANCONSTANT -> new SymbolData.Constant(
                    kind == S_MANCONSTANT,
                    new TypeIndex(buf.parseU32()),
                    Variant.parse(buf),
                    parseSymbolName(buf, kind));

            case S_UDT, S_UDT_ST, S_COBOLUDT, S_COBOLUDT_ST -> new SymbolData.UserDefinedType(
                    new TypeIndex(buf.parseU32()),
                    parseSymbolName(buf, kind));

            case S_MANYREG, S_MANYREG_ST, S_MANYREG2, S_MANYREG2_ST -> parseMultiRegister(buf, kind);

            case S_LDATA32, S_LDATA32_ST, S_GDATA32, S_GDATA32_ST,
                 S_LMANDATA, S_LMANDATA_ST, S_GMANDATA, S_GMANDATA_ST -> {
                boolean global = kind == S_GDATA32 || kind == S_GDATA32_ST
                        || kind == S_GMANDATA || kind == S_GMANDATA_ST;
                boolean managed = kind == S_LMANDATA || kind == S_LMANDATA_ST
                        || kind == S_GMANDATA || kind == S_GMANDATA_ST;
                yield new SymbolData.DataSymbol(global, managed,
                        new TypeIndex(buf.parseU32()),
                        parseInternalSectionOffset(buf),
                        parseSymbolName(buf, kind));
            }

            case S_PUB32, S_PUB32_ST -> {
                int flags = buf.parseU32();
                yield new SymbolData.PublicSymbol(
                        (flags & 0x1) != 0,
                        (flags & 0x2) != 0,
                        (flags & 0x4) != 0,
                        (flags & 0x8) != 0,
                        parseInternalSectionOffset(buf),
                        parseSymbolName(buf, kind));
            }

            case S_LPROC32, S_LPROC32_ST, S_GPROC32, S_GPROC32_ST,
                 S_LPROC32_ID, S_GPROC32_ID, S_LPROC32_DPC, S_LPROC32_DPC_ID -> {
                boolean global = kind == S_GPROC32 || kind == S_GPROC32_ST || kind == S_GPROC32_ID;
                boolean dpc = kind == S_LPROC32_DPC || kind == S_LPROC32_DPC_ID;
                SymbolIndex parent = parseOptionalIndex(buf);
                SymbolIndex end = new SymbolIndex(buf.parseU32());
                SymbolIndex next = parseOptionalIndex(buf);
                int len = buf.parseU32();
                int dbgStart = buf.parseU32();
                int dbgEnd = buf.parseU32();
                TypeIndex ti = new TypeIndex(buf.parseU32());
                PdbInternalSectionOffset off = parseInternalSectionOffset(buf);
                SymbolData.ProcedureFlags flags = SymbolData.ProcedureFlags.fromRaw(buf.parseU8());
                RawString name = parseSymbolName(buf, kind);
                yield new SymbolData.Procedure(global, dpc, parent, end, next, len, dbgStart, dbgEnd,
                        ti, off, flags, name);
            }

            case S_LTHREAD32, S_LTHREAD32_ST, S_GTHREAD32, S_GTHREAD32_ST -> {
                boolean global = kind == S_GTHREAD32 || kind == S_GTHREAD32_ST;
                yield new SymbolData.ThreadStorage(global,
                        new TypeIndex(buf.parseU32()),
                        parseInternalSectionOffset(buf),
                        parseSymbolName(buf, kind));
            }

            case S_COMPILE2, S_COMPILE2_ST, S_COMPILE3 -> parseCompileFlags(buf, kind);

            case S_UNAMESPACE, S_UNAMESPACE_ST -> new SymbolData.UsingNamespace(parseSymbolName(buf, kind));

            case S_PROCREF, S_PROCREF_ST, S_LPROCREF, S_LPROCREF_ST -> {
                boolean global = kind == S_PROCREF || kind == S_PROCREF_ST;
                int sumName = buf.parseU32();
                SymbolIndex symIdx = new SymbolIndex(buf.parseU32());
                Integer module = parseOptionalModule(buf);
                RawString name = parseOptionalName(buf, kind);
                yield new SymbolData.ProcedureReference(global, sumName, symIdx, module, name);
            }

            case S_TRAMPOLINE -> {
                SymbolData.TrampolineType tt = switch (buf.parseU16()) {
                    case 0x00 -> SymbolData.TrampolineType.INCREMENTAL;
                    case 0x01 -> SymbolData.TrampolineType.BRANCH_ISLAND;
                    default -> SymbolData.TrampolineType.UNKNOWN;
                };
                int size = buf.parseU16();
                int thunkOffset = buf.parseU32();
                int targetOffset = buf.parseU32();
                int thunkSection = buf.parseU16();
                int targetSection = buf.parseU16();
                yield new SymbolData.Trampoline(tt, size,
                        new PdbInternalSectionOffset(thunkSection, thunkOffset),
                        new PdbInternalSectionOffset(targetSection, targetOffset));
            }

            case S_DATAREF, S_DATAREF_ST -> {
                int sumName = buf.parseU32();
                SymbolIndex symIdx = new SymbolIndex(buf.parseU32());
                Integer module = parseOptionalModule(buf);
                RawString name = parseOptionalName(buf, kind);
                yield new SymbolData.DataReference(sumName, symIdx, module, name);
            }

            case S_ANNOTATIONREF -> {
                int sumName = buf.parseU32();
                SymbolIndex symIdx = new SymbolIndex(buf.parseU32());
                Integer module = parseOptionalModule(buf);
                RawString name = parseSymbolName(buf, kind);
                yield new SymbolData.AnnotationReference(sumName, symIdx, module, name);
            }

            case S_EXPORT -> new SymbolData.Export(
                    buf.parseU16(),
                    SymbolData.ExportSymbolFlags.fromRaw(buf.parseU16()),
                    parseSymbolName(buf, kind));

            case S_LOCAL -> new SymbolData.Local(
                    new TypeIndex(buf.parseU32()),
                    SymbolData.LocalVariableFlags.fromRaw(buf.parseU16()),
                    parseSymbolName(buf, kind));

            case S_BUILDINFO -> new SymbolData.BuildInfo(new IdIndex(buf.parseU32()));

            case S_INLINESITE, S_INLINESITE2 -> {
                SymbolIndex parent = parseOptionalIndex(buf);
                SymbolIndex end = new SymbolIndex(buf.parseU32());
                IdIndex inlinee = new IdIndex(buf.parseU32());
                Integer invocations = (kind == S_INLINESITE2) ? buf.parseU32() : null;
                int annotationLen = buf.length();
                int annotationOffset = buf.takeOffset(annotationLen);
                yield new SymbolData.InlineSite(parent, end, inlinee, invocations,
                        new BinaryAnnotations(buf.backingData(), annotationOffset, annotationLen));
            }

            case S_LABEL32, S_LABEL32_ST -> new SymbolData.Label(
                    parseInternalSectionOffset(buf),
                    SymbolData.ProcedureFlags.fromRaw(buf.parseU8()),
                    parseSymbolName(buf, kind));

            case S_BLOCK32, S_BLOCK32_ST -> new SymbolData.Block(
                    new SymbolIndex(buf.parseU32()),
                    new SymbolIndex(buf.parseU32()),
                    buf.parseU32(),
                    parseInternalSectionOffset(buf),
                    parseSymbolName(buf, kind));

            case S_REGREL32 -> new SymbolData.RegisterRelative(
                    buf.parseI32(),
                    new TypeIndex(buf.parseU32()),
                    new Register(buf.parseU16()),
                    parseSymbolName(buf, kind));

            case S_THUNK32, S_THUNK32_ST -> parseThunk(buf, kind);

            case S_SEPCODE -> {
                SymbolIndex parent = new SymbolIndex(buf.parseU32());
                SymbolIndex end = new SymbolIndex(buf.parseU32());
                int len = buf.parseU32();
                SymbolData.SeparatedCodeFlags flags = SymbolData.SeparatedCodeFlags.fromRaw(buf.parseU32());
                int offsetVal = buf.parseU32();
                int parentOffsetVal = buf.parseU32();
                int section = buf.parseU16();
                int parentSection = buf.parseU16();
                yield new SymbolData.SeparatedCode(parent, end, len, flags,
                        new PdbInternalSectionOffset(section, offsetVal),
                        new PdbInternalSectionOffset(parentSection, parentOffsetVal));
            }

            default -> throw PdbException.unimplementedSymbolKind(kind);
        };
    }

    private static SymbolData parseMultiRegister(ParseBuffer buf, int kind) throws PdbException {
        TypeIndex ti = new TypeIndex(buf.parseU32());
        int count = (kind == S_MANYREG2 || kind == S_MANYREG2_ST) ? buf.parseU16() : buf.parseU8();
        List<SymbolData.RegisterName> regs = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            regs.add(new SymbolData.RegisterName(new Register(buf.parseU16()), parseSymbolName(buf, kind)));
        }
        return new SymbolData.MultiRegisterVariable(ti, regs);
    }

    private static SymbolData parseCompileFlags(ParseBuffer buf, int kind) throws PdbException {
        boolean isCompile3 = kind == S_COMPILE3;
        boolean hasQfe = isCompile3;
        SourceLanguage language = SourceLanguage.fromRaw(buf.parseU8());
        int rawFlags = buf.parseU16();
        buf.parseU8();
        SymbolData.CompileFlagsData flags = SymbolData.CompileFlagsData.fromRaw(rawFlags, isCompile3);
        CpuType cpu = CpuType.fromRaw(buf.parseU16());
        SymbolData.CompilerVersion fv = readVersion(buf, hasQfe);
        SymbolData.CompilerVersion bv = readVersion(buf, hasQfe);
        RawString versionString = parseSymbolName(buf, kind);
        return new SymbolData.CompileFlagsSymbol(language, flags, cpu, fv, bv, versionString);
    }

    private static SymbolData.CompilerVersion readVersion(ParseBuffer buf, boolean hasQfe) throws PdbException {
        int major = buf.parseU16();
        int minor = buf.parseU16();
        int build = buf.parseU16();
        Integer qfe = hasQfe ? buf.parseU16() : null;
        return new SymbolData.CompilerVersion(major, minor, build, qfe);
    }

    private static SymbolData parseThunk(ParseBuffer buf, int kind) throws PdbException {
        SymbolIndex parent = parseOptionalIndex(buf);
        SymbolIndex end = new SymbolIndex(buf.parseU32());
        SymbolIndex next = parseOptionalIndex(buf);
        PdbInternalSectionOffset offset = parseInternalSectionOffset(buf);
        int len = buf.parseU16();
        int ord = buf.parseU8();
        RawString name = parseSymbolName(buf, kind);
        SymbolData.ThunkKind tk = switch (ord) {
            case 0 -> new SymbolData.ThunkKind.NoType();
            case 1 -> new SymbolData.ThunkKind.Adjustor(buf.parseU16(), buf.parseCString());
            case 2 -> new SymbolData.ThunkKind.VCall(buf.parseU16());
            case 3 -> new SymbolData.ThunkKind.PCode();
            case 4 -> new SymbolData.ThunkKind.Load();
            default -> new SymbolData.ThunkKind.Unknown(ord);
        };
        return new SymbolData.Thunk(parent, end, next, offset, len, tk, name);
    }

    static RawString parseSymbolName(ParseBuffer buf, int kind) throws PdbException {
        if (kind < S_ST_MAX) {
            return buf.parseU8PascalString();
        }
        return buf.parseCString();
    }

    static RawString parseOptionalName(ParseBuffer buf, int kind) throws PdbException {
        if (kind < S_ST_MAX) return null;
        return buf.parseCString();
    }

    private static SymbolIndex parseOptionalIndex(ParseBuffer buf) throws PdbException {
        int v = buf.parseU32();
        return v == 0 ? null : new SymbolIndex(v);
    }

    private static Integer parseOptionalModule(ParseBuffer buf) throws PdbException {
        int m = buf.parseU16();
        return m == 0 ? null : m - 1;
    }

    static PdbInternalSectionOffset parseInternalSectionOffset(ParseBuffer buf) throws PdbException {
        int offset = buf.parseU32();
        int section = buf.parseU16();
        return new PdbInternalSectionOffset(section, offset);
    }
}
