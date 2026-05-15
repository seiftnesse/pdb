package pl.seiftnesse.pdb.symbol;

import pl.seiftnesse.pdb.common.IdIndex;
import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;
import pl.seiftnesse.pdb.common.RawString;
import pl.seiftnesse.pdb.common.Register;
import pl.seiftnesse.pdb.common.SymbolIndex;
import pl.seiftnesse.pdb.common.TypeIndex;
import pl.seiftnesse.pdb.common.Variant;

import java.util.List;

public sealed interface SymbolData {

    record ScopeEnd() implements SymbolData {}
    record InlineSiteEnd() implements SymbolData {}
    record ProcedureEnd() implements SymbolData {}

    record ObjName(int signature, RawString name) implements SymbolData {}

    record RegisterVariable(TypeIndex typeIndex, Register register, RawString name) implements SymbolData {}

    record Constant(boolean managed, TypeIndex typeIndex, Variant value, RawString name) implements SymbolData {}

    record UserDefinedType(TypeIndex typeIndex, RawString name) implements SymbolData {}

    record MultiRegisterVariable(TypeIndex typeIndex, List<RegisterName> registers) implements SymbolData {}
    record RegisterName(Register register, RawString name) {}

    record DataSymbol(boolean global, boolean managed, TypeIndex typeIndex,
                      PdbInternalSectionOffset offset, RawString name) implements SymbolData {}

    record PublicSymbol(boolean code, boolean function, boolean managed, boolean msil,
                        PdbInternalSectionOffset offset, RawString name) implements SymbolData {}

    record ProcedureFlags(boolean nofpo, boolean intRet, boolean far, boolean never,
                          boolean notreached, boolean custCall, boolean noinline, boolean optdbginfo) {
        public static ProcedureFlags fromRaw(int v) {
            return new ProcedureFlags(
                    (v & 0x01) != 0,
                    (v & 0x02) != 0,
                    (v & 0x04) != 0,
                    (v & 0x08) != 0,
                    (v & 0x10) != 0,
                    (v & 0x20) != 0,
                    (v & 0x40) != 0,
                    (v & 0x80) != 0);
        }
    }

    record Procedure(boolean global, boolean dpc, SymbolIndex parent, SymbolIndex end,
                     SymbolIndex next, int len, int dbgStartOffset, int dbgEndOffset,
                     TypeIndex typeIndex, PdbInternalSectionOffset offset,
                     ProcedureFlags flags, RawString name) implements SymbolData {}

    record ThreadStorage(boolean global, TypeIndex typeIndex, PdbInternalSectionOffset offset,
                         RawString name) implements SymbolData {}

    record CompileFlagsData(boolean editAndContinue, boolean noDebugInfo, boolean linkTimeCodegen,
                            boolean noDataAlign, boolean managed, boolean securityChecks,
                            boolean hotPatch, boolean cvtcil, boolean msilModule,
                            boolean sdl, boolean pgo, boolean expModule) {
        public static CompileFlagsData fromRaw(int raw, boolean isCompile3) {
            return new CompileFlagsData(
                    (raw & 1) != 0,
                    ((raw >> 1) & 1) != 0,
                    ((raw >> 2) & 1) != 0,
                    ((raw >> 3) & 1) != 0,
                    ((raw >> 4) & 1) != 0,
                    ((raw >> 5) & 1) != 0,
                    ((raw >> 6) & 1) != 0,
                    ((raw >> 7) & 1) != 0,
                    ((raw >> 8) & 1) != 0,
                    ((raw >> 9) & 1) != 0 && isCompile3,
                    ((raw >> 10) & 1) != 0 && isCompile3,
                    ((raw >> 11) & 1) != 0 && isCompile3);
        }
    }

    record CompilerVersion(int major, int minor, int build, Integer qfe) {}

    record CompileFlagsSymbol(SourceLanguage language, CompileFlagsData flags, CpuType cpuType,
                              CompilerVersion frontendVersion, CompilerVersion backendVersion,
                              RawString versionString) implements SymbolData {}

    record UsingNamespace(RawString name) implements SymbolData {}

    record ProcedureReference(boolean global, int sumName, SymbolIndex symbolIndex,
                              Integer module, RawString name) implements SymbolData {}

    record DataReference(int sumName, SymbolIndex symbolIndex, Integer module,
                         RawString name) implements SymbolData {}

    record AnnotationReference(int sumName, SymbolIndex symbolIndex, Integer module,
                               RawString name) implements SymbolData {}

    enum TrampolineType { INCREMENTAL, BRANCH_ISLAND, UNKNOWN }

    record Trampoline(TrampolineType trampType, int size,
                      PdbInternalSectionOffset thunk, PdbInternalSectionOffset target) implements SymbolData {}

    record ExportSymbolFlags(boolean constant, boolean data, boolean privateFlag,
                             boolean noName, boolean ordinal, boolean forwarder) {
        public static ExportSymbolFlags fromRaw(int v) {
            return new ExportSymbolFlags(
                    (v & 0x01) != 0,
                    (v & 0x02) != 0,
                    (v & 0x04) != 0,
                    (v & 0x08) != 0,
                    (v & 0x10) != 0,
                    (v & 0x20) != 0);
        }
    }

    record Export(int ordinal, ExportSymbolFlags flags, RawString name) implements SymbolData {}

    record LocalVariableFlags(boolean isparam, boolean addrtaken, boolean compgenx,
                              boolean isaggregate, boolean isaliased, boolean isalias,
                              boolean isretvalue, boolean isoptimizedout,
                              boolean isenregGlob, boolean isenregStat) {
        public static LocalVariableFlags fromRaw(int v) {
            return new LocalVariableFlags(
                    (v & 0x01) != 0,
                    (v & 0x02) != 0,
                    (v & 0x04) != 0,
                    (v & 0x08) != 0,
                    (v & 0x10) != 0,
                    (v & 0x20) != 0,
                    (v & 0x40) != 0,
                    (v & 0x80) != 0,
                    (v & 0x100) != 0,
                    (v & 0x200) != 0);
        }
    }

    record Local(TypeIndex typeIndex, LocalVariableFlags flags, RawString name) implements SymbolData {}

    record BuildInfo(IdIndex id) implements SymbolData {}

    record InlineSite(SymbolIndex parent, SymbolIndex end, IdIndex inlinee,
                      Integer invocations, BinaryAnnotations annotations) implements SymbolData {}

    record Label(PdbInternalSectionOffset offset, ProcedureFlags flags, RawString name) implements SymbolData {}

    record Block(SymbolIndex parent, SymbolIndex end, int len,
                 PdbInternalSectionOffset offset, RawString name) implements SymbolData {}

    record RegisterRelative(int offset, TypeIndex typeIndex, Register register,
                            RawString name) implements SymbolData {}

    sealed interface ThunkKind {
        record NoType() implements ThunkKind {}
        record Adjustor(int delta, RawString target) implements ThunkKind {}
        record VCall(int entry) implements ThunkKind {}
        record PCode() implements ThunkKind {}
        record Load() implements ThunkKind {}
        record Unknown(int ord) implements ThunkKind {}
    }

    record Thunk(SymbolIndex parent, SymbolIndex end, SymbolIndex next,
                 PdbInternalSectionOffset offset, int len, ThunkKind kind,
                 RawString name) implements SymbolData {}

    record SeparatedCodeFlags(boolean isLexicalScope, boolean returnsToParent) {
        public static SeparatedCodeFlags fromRaw(int v) {
            return new SeparatedCodeFlags((v & 0x01) != 0, (v & 0x02) != 0);
        }
    }

    record SeparatedCode(SymbolIndex parent, SymbolIndex end, int len,
                         SeparatedCodeFlags flags,
                         PdbInternalSectionOffset offset,
                         PdbInternalSectionOffset parentOffset) implements SymbolData {}

    record FrameProcedureFlags(int value) {
        public boolean hasAlloca() { return (value & 0x00000001) != 0; }
        public boolean hasSetJmp() { return (value & 0x00000002) != 0; }
        public boolean hasLongJmp() { return (value & 0x00000004) != 0; }
        public boolean hasInlineAssembly() { return (value & 0x00000008) != 0; }
        public boolean hasExceptionHandling() { return (value & 0x00000010) != 0; }
        public boolean markedInline() { return (value & 0x00000020) != 0; }
        public boolean hasStructuredExceptionHandling() { return (value & 0x00000040) != 0; }
        public boolean naked() { return (value & 0x00000080) != 0; }
        public boolean securityChecks() { return (value & 0x00000100) != 0; }
        public boolean asynchronousExceptionHandling() { return (value & 0x00000200) != 0; }
        public boolean noStackOrderingForSecurityChecks() { return (value & 0x00000400) != 0; }
        public boolean inlined() { return (value & 0x00000800) != 0; }
        public boolean strictSecurityChecks() { return (value & 0x00001000) != 0; }
        public boolean safeBuffers() { return (value & 0x00002000) != 0; }
        public int encodedLocalBasePointer() { return (value >>> 14) & 0x3; }
        public int encodedParamBasePointer() { return (value >>> 16) & 0x3; }
        public boolean pogoCounts() { return (value & 0x00040000) != 0; }
        public boolean validPogoCounts() { return (value & 0x00080000) != 0; }
        public boolean optimizedForSpeed() { return (value & 0x00100000) != 0; }
        public boolean guardCfg() { return (value & 0x00200000) != 0; }
        public boolean guardCfw() { return (value & 0x00400000) != 0; }
    }

    record FrameProcedure(int frameSize, int padSize, int padOffset, int saveRegsSize,
                          int exceptionHandlerOffset, int exceptionHandlerSection,
                          FrameProcedureFlags flags) implements SymbolData {}

    record AddressRange(PdbInternalSectionOffset start, int sizeInBytes) {}

    record AddressGap(int gapStartOffset, int sizeInBytes) {}

    record DefRange(int program, AddressRange range, List<AddressGap> gaps) implements SymbolData {}

    record DefRangeSubField(int program, int offsetInParent,
                            AddressRange range, List<AddressGap> gaps) implements SymbolData {}

    record DefRangeRegister(Register register, int attributes,
                            AddressRange range, List<AddressGap> gaps) implements SymbolData {}

    record DefRangeFramePointerRel(int offsetToFramePointer,
                                   AddressRange range, List<AddressGap> gaps) implements SymbolData {}

    record DefRangeSubFieldRegister(Register register, int attributes, int flags,
                                    AddressRange range, List<AddressGap> gaps) implements SymbolData {}

    record DefRangeFramePointerRelFullScope(int offsetToFramePointer) implements SymbolData {}

    record DefRangeRegisterRel(Register baseRegister, int flags, int basePointerOffset,
                               AddressRange range, List<AddressGap> gaps) implements SymbolData {}

    enum FrameCookieKind {
        COPY, XOR_STACK_POINTER, XOR_FRAME_POINTER, XOR_R13;

        public static FrameCookieKind fromRaw(int v) {
            return switch (v) {
                case 0 -> COPY;
                case 1 -> XOR_STACK_POINTER;
                case 2 -> XOR_FRAME_POINTER;
                case 3 -> XOR_R13;
                default -> COPY;
            };
        }
    }

    record FrameCookie(int offset, Register register,
                       FrameCookieKind cookieKind, int flags) implements SymbolData {}

    record CallSiteInfo(PdbInternalSectionOffset offset, TypeIndex functionType) implements SymbolData {}

    record HeapAllocationSite(PdbInternalSectionOffset offset, int instructionSize,
                              TypeIndex functionType) implements SymbolData {}

    record EnvBlockEntry(RawString key, RawString value) {}

    record EnvBlock(boolean editAndContinue, List<EnvBlockEntry> entries) implements SymbolData {}

    record FileStatic(TypeIndex typeIndex, int moduleFilenameOffset,
                      LocalVariableFlags flags, RawString name) implements SymbolData {}

    enum FunctionListKind { CALLEES, CALLERS, INLINEES }

    record FunctionList(FunctionListKind kind, List<IdIndex> functions,
                        List<Integer> invocations) implements SymbolData {}

    record Annotation(PdbInternalSectionOffset offset,
                      List<RawString> strings) implements SymbolData {}

    record PogoData(int invocations, long dynamicInstructionCount,
                    int numberOfInstructions, int staticInstructionCount) implements SymbolData {}

    default RawString name() {
        return switch (this) {
            case ObjName d -> d.name;
            case Constant d -> d.name;
            case UserDefinedType d -> d.name;
            case DataSymbol d -> d.name;
            case PublicSymbol d -> d.name;
            case Procedure d -> d.name;
            case ThreadStorage d -> d.name;
            case UsingNamespace d -> d.name;
            case ProcedureReference d -> d.name;
            case DataReference d -> d.name;
            case AnnotationReference d -> d.name;
            case Export d -> d.name;
            case Local d -> d.name;
            case Label d -> d.name;
            case Block d -> d.name;
            case RegisterRelative d -> d.name;
            case Thunk d -> d.name;
            case FileStatic d -> d.name;
            default -> null;
        };
    }
}
