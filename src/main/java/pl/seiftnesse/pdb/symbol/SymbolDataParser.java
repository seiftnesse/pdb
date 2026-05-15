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

            case S_FRAMEPROC -> {
                int frameSize = buf.parseU32();
                int padSize = buf.parseU32();
                int padOffset = buf.parseU32();
                int saveRegsSize = buf.parseU32();
                int ehOffset = buf.parseU32();
                int ehSection = buf.parseU16();
                buf.parseU16();
                int flags = buf.parseU32();
                yield new SymbolData.FrameProcedure(frameSize, padSize, padOffset, saveRegsSize,
                        ehOffset, ehSection, new SymbolData.FrameProcedureFlags(flags));
            }

            case S_DEFRANGE -> {
                int program = buf.parseU32();
                SymbolData.AddressRange range = parseAddressRange(buf);
                yield new SymbolData.DefRange(program, range, parseGaps(buf));
            }

            case S_DEFRANGE_SUBFIELD -> {
                int program = buf.parseU32();
                int offsetInParent = buf.parseU32();
                SymbolData.AddressRange range = parseAddressRange(buf);
                yield new SymbolData.DefRangeSubField(program, offsetInParent, range, parseGaps(buf));
            }

            case S_DEFRANGE_REGISTER -> {
                Register reg = new Register(buf.parseU16());
                int attr = buf.parseU16();
                SymbolData.AddressRange range = parseAddressRange(buf);
                yield new SymbolData.DefRangeRegister(reg, attr, range, parseGaps(buf));
            }

            case S_DEFRANGE_FRAMEPOINTER_REL -> {
                int offsetToFp = buf.parseI32();
                SymbolData.AddressRange range = parseAddressRange(buf);
                yield new SymbolData.DefRangeFramePointerRel(offsetToFp, range, parseGaps(buf));
            }

            case S_DEFRANGE_SUBFIELD_REGISTER -> {
                Register reg = new Register(buf.parseU16());
                int attr = buf.parseU16();
                int flags = buf.parseU32();
                SymbolData.AddressRange range = parseAddressRange(buf);
                yield new SymbolData.DefRangeSubFieldRegister(reg, attr, flags, range, parseGaps(buf));
            }

            case S_DEFRANGE_FRAMEPOINTER_REL_FULL_SCOPE -> new SymbolData.DefRangeFramePointerRelFullScope(buf.parseI32());

            case S_DEFRANGE_REGISTER_REL -> {
                Register baseReg = new Register(buf.parseU16());
                int flags = buf.parseU16();
                int basePtrOff = buf.parseI32();
                SymbolData.AddressRange range = parseAddressRange(buf);
                yield new SymbolData.DefRangeRegisterRel(baseReg, flags, basePtrOff, range, parseGaps(buf));
            }

            case S_FRAMECOOKIE -> {
                int cookieOffset = buf.parseI32();
                Register reg = new Register(buf.parseU16());
                int cookieType = buf.parseU8();
                int cookieFlags = buf.parseU8();
                yield new SymbolData.FrameCookie(cookieOffset, reg,
                        SymbolData.FrameCookieKind.fromRaw(cookieType), cookieFlags);
            }

            case S_CALLSITEINFO -> {
                PdbInternalSectionOffset off = parseInternalSectionOffset(buf);
                buf.parseU16();
                TypeIndex ti = new TypeIndex(buf.parseU32());
                yield new SymbolData.CallSiteInfo(off, ti);
            }

            case S_HEAPALLOCSITE -> {
                PdbInternalSectionOffset off = parseInternalSectionOffset(buf);
                int instrSize = buf.parseU16();
                TypeIndex ti = new TypeIndex(buf.parseU32());
                yield new SymbolData.HeapAllocationSite(off, instrSize, ti);
            }

            case S_ENVBLOCK -> {
                int flags = buf.parseU8();
                List<SymbolData.EnvBlockEntry> entries = new ArrayList<>();
                while (!buf.isEmpty()) {
                    if (buf.peekU8() == 0) {
                        buf.parseU8();
                        break;
                    }
                    RawString key = buf.parseCString();
                    if (buf.isEmpty()) {
                        entries.add(new SymbolData.EnvBlockEntry(key, RawString.of("")));
                        break;
                    }
                    RawString value = buf.parseCString();
                    entries.add(new SymbolData.EnvBlockEntry(key, value));
                }
                yield new SymbolData.EnvBlock((flags & 0x01) != 0, entries);
            }

            case S_FILESTATIC -> {
                TypeIndex ti = new TypeIndex(buf.parseU32());
                int modOffset = buf.parseU32();
                SymbolData.LocalVariableFlags flags = SymbolData.LocalVariableFlags.fromRaw(buf.parseU16());
                RawString name = buf.parseCString();
                yield new SymbolData.FileStatic(ti, modOffset, flags, name);
            }

            case S_CALLEES, S_CALLERS, S_INLINEES -> {
                SymbolData.FunctionListKind flk = switch (kind) {
                    case S_CALLEES -> SymbolData.FunctionListKind.CALLEES;
                    case S_CALLERS -> SymbolData.FunctionListKind.CALLERS;
                    case S_INLINEES -> SymbolData.FunctionListKind.INLINEES;
                    default -> throw new IllegalStateException();
                };
                int numFuncs = buf.parseU32();
                List<IdIndex> funcs = new ArrayList<>(numFuncs);
                for (int i = 0; i < numFuncs; i++) {
                    funcs.add(new IdIndex(buf.parseU32()));
                }
                int remainingCounts = Math.min(numFuncs, buf.length() / 4);
                List<Integer> invocations = new ArrayList<>(remainingCounts);
                for (int i = 0; i < remainingCounts; i++) {
                    invocations.add(buf.parseU32());
                }
                yield new SymbolData.FunctionList(flk, funcs, invocations);
            }

            case S_ANNOTATION -> {
                PdbInternalSectionOffset off = parseInternalSectionOffset(buf);
                int numStrings = buf.parseU16();
                List<RawString> strings = new ArrayList<>(numStrings);
                for (int i = 0; i < numStrings && !buf.isEmpty(); i++) {
                    strings.add(buf.parseCString());
                }
                yield new SymbolData.Annotation(off, strings);
            }

            case S_POGODATA -> {
                int inv = buf.parseU32();
                long dyn = buf.parseU64();
                int numInstr = buf.parseU32();
                int staticInstr = buf.parseU32();
                yield new SymbolData.PogoData(inv, dyn, numInstr, staticInstr);
            }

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

    private static SymbolData.AddressRange parseAddressRange(ParseBuffer buf) throws PdbException {
        PdbInternalSectionOffset start = parseInternalSectionOffset(buf);
        int size = buf.parseU16();
        return new SymbolData.AddressRange(start, size);
    }

    private static List<SymbolData.AddressGap> parseGaps(ParseBuffer buf) throws PdbException {
        int count = buf.length() / 4;
        List<SymbolData.AddressGap> gaps = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            int gapStart = buf.parseU16();
            int gapSize = buf.parseU16();
            gaps.add(new SymbolData.AddressGap(gapStart, gapSize));
        }
        return gaps;
    }
}
