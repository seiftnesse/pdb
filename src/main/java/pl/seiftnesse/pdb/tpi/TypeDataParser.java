package pl.seiftnesse.pdb.tpi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.RawString;
import pl.seiftnesse.pdb.common.TypeIndex;
import pl.seiftnesse.pdb.common.Variant;

import java.util.ArrayList;
import java.util.List;

import static pl.seiftnesse.pdb.tpi.Constants.*;

public final class TypeDataParser {

    private TypeDataParser() {}

    public static TypeData parse(ParseBuffer buf) throws PdbException {
        int leaf = buf.parseU16();
        return switch (leaf) {
            case LF_CLASS, LF_CLASS_ST, LF_STRUCTURE, LF_STRUCTURE_ST, LF_INTERFACE -> {
                TypeData.ClassKind kind = switch (leaf) {
                    case LF_CLASS, LF_CLASS_ST -> TypeData.ClassKind.CLASS;
                    case LF_STRUCTURE, LF_STRUCTURE_ST -> TypeData.ClassKind.STRUCT;
                    case LF_INTERFACE -> TypeData.ClassKind.INTERFACE;
                    default -> throw new IllegalStateException();
                };
                int count = buf.parseU16();
                TypeData.TypeProperties props = new TypeData.TypeProperties(buf.parseU16());
                TypeIndex fields = parseOptionalTypeIndex(buf);
                TypeIndex derivedFrom = parseOptionalTypeIndex(buf);
                TypeIndex vtable = parseOptionalTypeIndex(buf);
                long size = parseUnsigned(buf);
                RawString name = parseString(leaf, buf);
                RawString uniqueName = props.hasUniqueName() ? parseString(leaf, buf) : null;
                yield new TypeData.ClassType(kind, count, props, fields, derivedFrom, vtable,
                        size, name, uniqueName);
            }
            case LF_STRUCTURE19, LF_CLASS2, LF_INTERFACE2 -> {
                TypeData.ClassKind kind = switch (leaf) {
                    case LF_CLASS2 -> TypeData.ClassKind.CLASS;
                    case LF_STRUCTURE19 -> TypeData.ClassKind.STRUCT;
                    case LF_INTERFACE2 -> TypeData.ClassKind.INTERFACE;
                    default -> throw new IllegalStateException();
                };
                TypeData.TypeProperties props = new TypeData.TypeProperties(buf.parseU32());
                TypeIndex fields = parseOptionalTypeIndex(buf);
                TypeIndex derivedFrom = parseOptionalTypeIndex(buf);
                TypeIndex vtable = parseOptionalTypeIndex(buf);
                int count = buf.parseU16();
                long size = parseUnsigned(buf);
                RawString name = parseString(leaf, buf);
                RawString uniqueName = props.hasUniqueName() ? parseString(leaf, buf) : null;
                yield new TypeData.ClassType(kind, count, props, fields,
                        derivedFrom, vtable, size, name, uniqueName);
            }
            case LF_UNION2 -> {
                TypeData.TypeProperties props = new TypeData.TypeProperties(buf.parseU32());
                TypeIndex fields = new TypeIndex(buf.parseU32());
                int count = buf.parseU16();
                long size = parseUnsigned(buf);
                RawString name = parseString(leaf, buf);
                RawString uniqueName = props.hasUniqueName() ? parseString(leaf, buf) : null;
                yield new TypeData.UnionType(count, props, fields, size, name, uniqueName);
            }
            case LF_VTSHAPE -> {
                int count = buf.parseU16();
                List<TypeData.VTableSlotKind> descriptors = new ArrayList<>(count);
                int byteCount = (count + 1) / 2;
                for (int i = 0; i < byteCount; i++) {
                    int b = buf.parseU8();
                    descriptors.add(TypeData.VTableSlotKind.fromNibble(b & 0x0F));
                    if (descriptors.size() < count) {
                        descriptors.add(TypeData.VTableSlotKind.fromNibble((b >>> 4) & 0x0F));
                    }
                }
                yield new TypeData.VTableShape(descriptors);
            }
            case LF_VFTABLE -> {
                TypeIndex owner = new TypeIndex(buf.parseU32());
                TypeIndex baseVtable = parseOptionalTypeIndex(buf);
                int offsetInObject = buf.parseU32();
                int namesLength = buf.parseU32();
                ParseBuffer names = buf.subView(namesLength);
                List<RawString> methodNames = new ArrayList<>();
                while (!names.isEmpty()) {
                    if (names.peekU8() == 0) {
                        names.parseU8();
                        break;
                    }
                    methodNames.add(names.parseCString());
                }
                yield new TypeData.VTable(owner, baseVtable, offsetInObject, methodNames);
            }
            case LF_MEMBER, LF_MEMBER_ST -> new TypeData.MemberType(
                    new TypeData.FieldAttributes(buf.parseU16()),
                    new TypeIndex(buf.parseU32()),
                    parseUnsigned(buf),
                    parseString(leaf, buf));
            case LF_NESTTYPE, LF_NESTTYPE_ST, LF_NESTTYPEEX, LF_NESTTYPEEX_ST -> {
                int rawAttr = (leaf == LF_NESTTYPEEX || leaf == LF_NESTTYPEEX_ST)
                        ? buf.parseU16()
                        : (buf.parseU16() & 0);
                if (leaf != LF_NESTTYPEEX && leaf != LF_NESTTYPEEX_ST) {
                    rawAttr = 0;
                }
                yield new TypeData.NestedType(
                        new TypeData.FieldAttributes(rawAttr),
                        new TypeIndex(buf.parseU32()),
                        parseString(leaf, buf));
            }
            case LF_MFUNCTION -> new TypeData.MemberFunctionType(
                    new TypeIndex(buf.parseU32()),
                    new TypeIndex(buf.parseU32()),
                    parseOptionalTypeIndex(buf),
                    new TypeData.FunctionAttributes(buf.parseU16()),
                    buf.parseU16(),
                    new TypeIndex(buf.parseU32()),
                    buf.parseU32());
            case LF_METHOD, LF_METHOD_ST -> new TypeData.OverloadedMethodType(
                    buf.parseU16(),
                    new TypeIndex(buf.parseU32()),
                    parseString(leaf, buf));
            case LF_ONEMETHOD, LF_ONEMETHOD_ST -> {
                TypeData.FieldAttributes attr = new TypeData.FieldAttributes(buf.parseU16());
                TypeIndex methodType = new TypeIndex(buf.parseU32());
                Integer vtableOffset = attr.isIntroVirtual() ? buf.parseU32() : null;
                yield new TypeData.MethodType(attr, methodType, vtableOffset, parseString(leaf, buf));
            }
            case LF_BCLASS, LF_BINTERFACE -> new TypeData.BaseClassType(
                    leaf == LF_BCLASS ? TypeData.ClassKind.CLASS : TypeData.ClassKind.INTERFACE,
                    new TypeData.FieldAttributes(buf.parseU16()),
                    new TypeIndex(buf.parseU32()),
                    (int) parseUnsigned(buf));
            case LF_VFUNCTAB -> {
                buf.parseU16();
                yield new TypeData.VirtualFunctionTablePointerType(new TypeIndex(buf.parseU32()));
            }
            case LF_STMEMBER, LF_STMEMBER_ST -> new TypeData.StaticMemberType(
                    new TypeData.FieldAttributes(buf.parseU16()),
                    new TypeIndex(buf.parseU32()),
                    parseString(leaf, buf));
            case LF_POINTER -> {
                TypeIndex underlying = new TypeIndex(buf.parseU32());
                TypeData.PointerAttributes attr = new TypeData.PointerAttributes(buf.parseU32());
                TypeIndex containing = attr.pointerToMember() ? new TypeIndex(buf.parseU32()) : null;
                yield new TypeData.PointerType(underlying, attr, containing);
            }
            case LF_PROCEDURE -> new TypeData.ProcedureType(
                    parseOptionalTypeIndex(buf),
                    new TypeData.FunctionAttributes(buf.parseU16()),
                    buf.parseU16(),
                    new TypeIndex(buf.parseU32()));
            case LF_MODIFIER -> {
                TypeIndex underlying = new TypeIndex(buf.parseU32());
                int flags = buf.parseU16();
                yield new TypeData.ModifierType(underlying,
                        (flags & 0x01) != 0,
                        (flags & 0x02) != 0,
                        (flags & 0x04) != 0);
            }
            case LF_ENUM, LF_ENUM_ST -> {
                int count = buf.parseU16();
                TypeData.TypeProperties props = new TypeData.TypeProperties(buf.parseU16());
                TypeIndex underlying = new TypeIndex(buf.parseU32());
                TypeIndex fields = new TypeIndex(buf.parseU32());
                RawString name = parseString(leaf, buf);
                RawString uniqueName = props.hasUniqueName() ? parseString(leaf, buf) : null;
                yield new TypeData.EnumerationType(count, props, underlying, fields, name, uniqueName);
            }
            case LF_ENUMERATE, LF_ENUMERATE_ST -> new TypeData.EnumerateType(
                    new TypeData.FieldAttributes(buf.parseU16()),
                    Variant.parse(buf),
                    parseString(leaf, buf));
            case LF_ARRAY, LF_ARRAY_ST, LF_STRIDED_ARRAY -> {
                TypeIndex element = new TypeIndex(buf.parseU32());
                TypeIndex indexing = new TypeIndex(buf.parseU32());
                Integer stride = (leaf == LF_STRIDED_ARRAY) ? buf.parseU32() : null;
                List<Integer> dims = new ArrayList<>();
                while (true) {
                    long dim = parseUnsigned(buf);
                    if (dim > 0xFFFF_FFFFL) {
                        throw PdbException.unimplemented("u64 array sizes");
                    }
                    dims.add((int) dim);
                    if (buf.isEmpty()) throw PdbException.eof();
                    if (buf.peekU8() == 0x00) {
                        buf.parseU8();
                        break;
                    }
                }
                parsePadding(buf);
                yield new TypeData.ArrayType(element, indexing, stride, dims);
            }
            case LF_UNION, LF_UNION_ST -> {
                int count = buf.parseU16();
                TypeData.TypeProperties props = new TypeData.TypeProperties(buf.parseU16());
                TypeIndex fields = new TypeIndex(buf.parseU32());
                long size = parseUnsigned(buf);
                RawString name = parseString(leaf, buf);
                RawString uniqueName = props.hasUniqueName() ? parseString(leaf, buf) : null;
                yield new TypeData.UnionType(count, props, fields, size, name, uniqueName);
            }
            case LF_BITFIELD -> new TypeData.BitfieldType(
                    new TypeIndex(buf.parseU32()),
                    buf.parseU8(),
                    buf.parseU8());
            case LF_VBCLASS, LF_IVBCLASS -> new TypeData.VirtualBaseClassType(
                    leaf == LF_VBCLASS,
                    new TypeData.FieldAttributes(buf.parseU16()),
                    new TypeIndex(buf.parseU32()),
                    new TypeIndex(buf.parseU32()),
                    (int) parseUnsigned(buf),
                    (int) parseUnsigned(buf));
            case LF_FIELDLIST -> {
                List<TypeData> fields = new ArrayList<>();
                TypeIndex continuation = null;
                while (!buf.isEmpty()) {
                    int peek = buf.peekU16();
                    if (peek == LF_INDEX) {
                        buf.parseU16();
                        continuation = new TypeIndex(buf.parseU32());
                    } else {
                        fields.add(parse(buf));
                    }
                    parsePadding(buf);
                }
                yield new TypeData.FieldList(fields, continuation);
            }
            case LF_ARGLIST -> {
                int count = buf.parseU32();
                List<TypeIndex> args = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    args.add(new TypeIndex(buf.parseU32()));
                }
                yield new TypeData.ArgumentList(args);
            }
            case LF_METHODLIST -> {
                List<TypeData.MethodListEntry> methods = new ArrayList<>();
                while (!buf.isEmpty()) {
                    TypeData.FieldAttributes attr = new TypeData.FieldAttributes(buf.parseU16());
                    buf.parseU16();
                    TypeIndex methodType = new TypeIndex(buf.parseU32());
                    Integer vtableOffset = attr.isIntroVirtual() ? buf.parseU32() : null;
                    methods.add(new TypeData.MethodListEntry(attr, methodType, vtableOffset));
                }
                yield new TypeData.MethodList(methods);
            }
            default -> throw PdbException.unimplementedTypeKind(leaf);
        };
    }

    static TypeIndex parseOptionalTypeIndex(ParseBuffer buf) throws PdbException {
        int idx = buf.parseU32();
        if (idx == 0 || idx == 0xFFFF) return null;
        return new TypeIndex(idx);
    }

    static RawString parseString(int leaf, ParseBuffer buf) throws PdbException {
        if (leaf > LF_ST_MAX) {
            return buf.parseCString();
        }
        return buf.parseU8PascalString();
    }

    static void parsePadding(ParseBuffer buf) throws PdbException {
        while (!buf.isEmpty() && buf.peekU8() >= 0xF0) {
            int pad = buf.parseU8();
            if (pad > 0xF0) {
                buf.take((pad & 0x0F) - 1);
            }
        }
    }

    static long parseUnsigned(ParseBuffer buf) throws PdbException {
        int leaf = buf.parseU16();
        if (leaf < LF_NUMERIC) {
            return leaf;
        }
        return switch (leaf) {
            case LF_CHAR -> buf.parseU8();
            case LF_USHORT -> buf.parseU16();
            case LF_ULONG -> buf.parseU32AsLong();
            case LF_UQUADWORD -> buf.parseU64();
            default -> throw PdbException.unexpectedNumericPrefix(leaf);
        };
    }
}
