package pl.seiftnesse.pdb.symbol;

public final class SymbolKindConstants {

    private SymbolKindConstants() {}

    public static final int S_END = 0x0006;
    public static final int S_SKIP = 0x0007;
    public static final int S_ALIGN = 0x0402;

    public static final int S_OBJNAME_ST = 0x0009;
    public static final int S_GPROC16 = 0x0105;
    public static final int S_LPROC16 = 0x0104;
    public static final int S_BLOCK16 = 0x0107;
    public static final int S_WITH16 = 0x0108;
    public static final int S_THUNK16 = 0x0106;

    public static final int S_ST_MAX = 0x1100;

    public static final int S_OBJNAME = 0x1101;
    public static final int S_THUNK32 = 0x1102;
    public static final int S_THUNK32_ST = 0x0206;
    public static final int S_BLOCK32 = 0x1103;
    public static final int S_BLOCK32_ST = 0x0207;
    public static final int S_WITH32 = 0x1104;
    public static final int S_WITH32_ST = 0x0208;
    public static final int S_LABEL32 = 0x1105;
    public static final int S_LABEL32_ST = 0x0209;
    public static final int S_REGISTER = 0x1106;
    public static final int S_REGISTER_ST = 0x1001;
    public static final int S_CONSTANT = 0x1107;
    public static final int S_CONSTANT_ST = 0x1002;
    public static final int S_UDT = 0x1108;
    public static final int S_UDT_ST = 0x1003;
    public static final int S_COBOLUDT = 0x1109;
    public static final int S_COBOLUDT_ST = 0x1004;
    public static final int S_MANYREG = 0x110a;
    public static final int S_MANYREG_ST = 0x1005;
    public static final int S_LDATA32 = 0x110c;
    public static final int S_LDATA32_ST = 0x1007;
    public static final int S_GDATA32 = 0x110d;
    public static final int S_GDATA32_ST = 0x1008;
    public static final int S_PUB32 = 0x110e;
    public static final int S_PUB32_ST = 0x1009;
    public static final int S_LPROC32 = 0x110f;
    public static final int S_LPROC32_ST = 0x100a;
    public static final int S_GPROC32 = 0x1110;
    public static final int S_GPROC32_ST = 0x100b;
    public static final int S_REGREL32 = 0x1111;
    public static final int S_LTHREAD32 = 0x1112;
    public static final int S_LTHREAD32_ST = 0x100e;
    public static final int S_GTHREAD32 = 0x1113;
    public static final int S_GTHREAD32_ST = 0x100f;

    public static final int S_LPROCMIPS = 0x1114;
    public static final int S_LPROCMIPS_ST = 0x1010;
    public static final int S_GPROCMIPS = 0x1115;
    public static final int S_GPROCMIPS_ST = 0x1011;

    public static final int S_COMPILE2 = 0x1116;
    public static final int S_COMPILE2_ST = 0x1013;
    public static final int S_MANYREG2 = 0x1117;
    public static final int S_MANYREG2_ST = 0x1014;
    public static final int S_LPROCIA64 = 0x1118;
    public static final int S_LPROCIA64_ST = 0x1015;
    public static final int S_GPROCIA64 = 0x1119;
    public static final int S_GPROCIA64_ST = 0x1016;

    public static final int S_LMANDATA = 0x111c;
    public static final int S_LMANDATA_ST = 0x1020;
    public static final int S_GMANDATA = 0x111d;
    public static final int S_GMANDATA_ST = 0x1021;
    public static final int S_GMANPROC = 0x112a;
    public static final int S_GMANPROC_ST = 0x101a;
    public static final int S_LMANPROC = 0x112b;
    public static final int S_LMANPROC_ST = 0x101b;

    public static final int S_UNAMESPACE = 0x1124;
    public static final int S_UNAMESPACE_ST = 0x1029;

    public static final int S_PROCREF = 0x1125;
    public static final int S_PROCREF_ST = 0x0400;
    public static final int S_DATAREF = 0x1126;
    public static final int S_DATAREF_ST = 0x0401;
    public static final int S_LPROCREF = 0x1127;
    public static final int S_LPROCREF_ST = 0x0403;
    public static final int S_ANNOTATIONREF = 0x1128;

    public static final int S_TRAMPOLINE = 0x112c;
    public static final int S_MANCONSTANT = 0x112d;

    public static final int S_SEPCODE = 0x1132;
    public static final int S_SECTION = 0x1136;
    public static final int S_COFFGROUP = 0x1137;
    public static final int S_EXPORT = 0x1138;

    public static final int S_COMPILE3 = 0x113c;
    public static final int S_ENVBLOCK = 0x113d;

    public static final int S_FRAMEPROC = 0x1012;
    public static final int S_ANNOTATION = 0x1019;
    public static final int S_CALLSITEINFO = 0x1139;
    public static final int S_FRAMECOOKIE = 0x113a;
    public static final int S_FILESTATIC = 0x1153;
    public static final int S_CALLEES = 0x115a;
    public static final int S_CALLERS = 0x115b;
    public static final int S_POGODATA = 0x115c;
    public static final int S_HEAPALLOCSITE = 0x115e;
    public static final int S_INLINEES = 0x1168;

    public static final int S_LOCAL = 0x113e;
    public static final int S_DEFRANGE = 0x113f;
    public static final int S_DEFRANGE_SUBFIELD = 0x1140;
    public static final int S_DEFRANGE_REGISTER = 0x1141;
    public static final int S_DEFRANGE_FRAMEPOINTER_REL = 0x1142;
    public static final int S_DEFRANGE_SUBFIELD_REGISTER = 0x1143;
    public static final int S_DEFRANGE_FRAMEPOINTER_REL_FULL_SCOPE = 0x1144;
    public static final int S_DEFRANGE_REGISTER_REL = 0x1145;

    public static final int S_LPROC32_ID = 0x1146;
    public static final int S_GPROC32_ID = 0x1147;
    public static final int S_LPROCMIPS_ID = 0x1148;
    public static final int S_GPROCMIPS_ID = 0x1149;
    public static final int S_LPROCIA64_ID = 0x114a;
    public static final int S_GPROCIA64_ID = 0x114b;

    public static final int S_BUILDINFO = 0x114c;
    public static final int S_INLINESITE = 0x114d;
    public static final int S_INLINESITE_END = 0x114e;
    public static final int S_PROC_ID_END = 0x114f;

    public static final int S_LPROC32_DPC = 0x1155;
    public static final int S_LPROC32_DPC_ID = 0x1156;

    public static final int S_INLINESITE2 = 0x115d;
}
