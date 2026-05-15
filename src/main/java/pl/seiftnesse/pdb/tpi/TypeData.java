package pl.seiftnesse.pdb.tpi;

import pl.seiftnesse.pdb.common.RawString;
import pl.seiftnesse.pdb.common.TypeIndex;
import pl.seiftnesse.pdb.common.Variant;

import java.util.List;

public sealed interface TypeData permits
        PrimitiveType,
        TypeData.ClassType,
        TypeData.MemberType,
        TypeData.MemberFunctionType,
        TypeData.OverloadedMethodType,
        TypeData.MethodType,
        TypeData.StaticMemberType,
        TypeData.NestedType,
        TypeData.BaseClassType,
        TypeData.VirtualBaseClassType,
        TypeData.VirtualFunctionTablePointerType,
        TypeData.ProcedureType,
        TypeData.PointerType,
        TypeData.ModifierType,
        TypeData.EnumerationType,
        TypeData.EnumerateType,
        TypeData.ArrayType,
        TypeData.UnionType,
        TypeData.BitfieldType,
        TypeData.FieldList,
        TypeData.ArgumentList,
        TypeData.MethodList,
        TypeData.VTableShape,
        TypeData.VTable {

    default RawString name() {
        return switch (this) {
            case ClassType c -> c.name;
            case MemberType m -> m.name;
            case OverloadedMethodType m -> m.name;
            case StaticMemberType s -> s.name;
            case NestedType n -> n.name;
            case EnumerationType e -> e.name;
            case EnumerateType e -> e.name;
            case UnionType u -> u.name;
            default -> null;
        };
    }

    enum ClassKind { CLASS, STRUCT, INTERFACE }

    record TypeProperties(int value) {
        public boolean packed() { return (value & 0x0001) != 0; }
        public boolean constructors() { return (value & 0x0002) != 0; }
        public boolean overloadedOperators() { return (value & 0x0004) != 0; }
        public boolean isNestedType() { return (value & 0x0008) != 0; }
        public boolean containsNestedTypes() { return (value & 0x0010) != 0; }
        public boolean overloadedAssignment() { return (value & 0x0020) != 0; }
        public boolean overloadedCasting() { return (value & 0x0040) != 0; }
        public boolean forwardReference() { return (value & 0x0080) != 0; }
        public boolean scopedDefinition() { return (value & 0x0100) != 0; }
        public boolean hasUniqueName() { return (value & 0x0200) != 0; }
        public boolean sealed_() { return (value & 0x0400) != 0; }
        public int hfa() { return (value & 0x1800) >>> 11; }
        public boolean intrinsicType() { return (value & 0x1000) != 0; }
        public int mocom() { return (value & 0x6000) >>> 14; }
    }

    record FieldAttributes(int value) {
        public int access() { return value & 0x0003; }
        int methodProperties() { return (value & 0x001C) >>> 2; }
        public boolean isStatic() { return methodProperties() == 0x02; }
        public boolean isVirtual() { return methodProperties() == 0x01; }
        public boolean isPureVirtual() { return methodProperties() == 0x05; }
        public boolean isIntroVirtual() {
            int p = methodProperties();
            return p == 0x04 || p == 0x06;
        }
    }

    record FunctionAttributes(int value) {
        public int callingConvention() { return value & 0xFF; }
        public boolean cxxReturnUdt() { return (value & 0x0100) != 0; }
        public boolean isConstructor() { return (value & 0x0200) != 0; }
        public boolean isConstructorWithVirtualBases() { return (value & 0x0400) != 0; }
    }

    enum PointerKind {
        NEAR16, FAR16, HUGE16, BASE_SEG, BASE_VAL, BASE_SEG_VAL, BASE_ADDR,
        BASE_SEG_ADDR, BASE_TYPE, BASE_SELF, NEAR32, FAR32, PTR64
    }

    enum PointerMode {
        POINTER, L_VALUE_REFERENCE, MEMBER, MEMBER_FUNCTION, R_VALUE_REFERENCE
    }

    record PointerAttributes(int value) {
        public PointerKind pointerKind() {
            return switch (value & 0x1F) {
                case 0x00 -> PointerKind.NEAR16;
                case 0x01 -> PointerKind.FAR16;
                case 0x02 -> PointerKind.HUGE16;
                case 0x03 -> PointerKind.BASE_SEG;
                case 0x04 -> PointerKind.BASE_VAL;
                case 0x05 -> PointerKind.BASE_SEG_VAL;
                case 0x06 -> PointerKind.BASE_ADDR;
                case 0x07 -> PointerKind.BASE_SEG_ADDR;
                case 0x08 -> PointerKind.BASE_TYPE;
                case 0x09 -> PointerKind.BASE_SELF;
                case 0x0a -> PointerKind.NEAR32;
                case 0x0b -> PointerKind.FAR32;
                case 0x0c -> PointerKind.PTR64;
                default -> throw new IllegalStateException("invalid pointer kind");
            };
        }

        public PointerMode pointerMode() {
            return switch ((value >>> 5) & 0x7) {
                case 0x00 -> PointerMode.POINTER;
                case 0x01 -> PointerMode.L_VALUE_REFERENCE;
                case 0x02 -> PointerMode.MEMBER;
                case 0x03 -> PointerMode.MEMBER_FUNCTION;
                case 0x04 -> PointerMode.R_VALUE_REFERENCE;
                default -> throw new IllegalStateException("invalid pointer mode");
            };
        }

        public boolean pointerToMember() {
            PointerMode m = pointerMode();
            return m == PointerMode.MEMBER || m == PointerMode.MEMBER_FUNCTION;
        }

        public boolean isFlat32() { return (value & 0x100) != 0; }
        public boolean isVolatile() { return (value & 0x200) != 0; }
        public boolean isConst() { return (value & 0x400) != 0; }
        public boolean isUnaligned() { return (value & 0x800) != 0; }
        public boolean isRestrict() { return (value & 0x1000) != 0; }

        public boolean isReference() {
            PointerMode m = pointerMode();
            return m == PointerMode.L_VALUE_REFERENCE || m == PointerMode.R_VALUE_REFERENCE;
        }

        public int size() {
            int s = (value >>> 13) & 0x3F;
            if (s != 0) return s;
            return switch (pointerKind()) {
                case NEAR32, FAR32 -> 4;
                case PTR64 -> 8;
                default -> 0;
            };
        }

        public boolean isMocom() { return (value & 0x40000) != 0; }
    }

    record ClassType(
            ClassKind kind, int count, TypeProperties properties,
            TypeIndex fields, TypeIndex derivedFrom, TypeIndex vtableShape,
            long size, RawString name, RawString uniqueName) implements TypeData {}

    record MemberType(FieldAttributes attributes, TypeIndex fieldType,
                      long offset, RawString name) implements TypeData {}

    record MemberFunctionType(TypeIndex returnType, TypeIndex classType,
                              TypeIndex thisPointerType, FunctionAttributes attributes,
                              int parameterCount, TypeIndex argumentList,
                              int thisAdjustment) implements TypeData {}

    record OverloadedMethodType(int count, TypeIndex methodList, RawString name) implements TypeData {}

    record MethodType(FieldAttributes attributes, TypeIndex methodType,
                      Integer vtableOffset, RawString name) implements TypeData {}

    record StaticMemberType(FieldAttributes attributes, TypeIndex fieldType,
                            RawString name) implements TypeData {}

    record NestedType(FieldAttributes attributes, TypeIndex nestedType,
                      RawString name) implements TypeData {}

    record BaseClassType(ClassKind kind, FieldAttributes attributes,
                         TypeIndex baseClass, int offset) implements TypeData {}

    record VirtualBaseClassType(boolean direct, FieldAttributes attributes,
                                TypeIndex baseClass, TypeIndex basePointer,
                                int basePointerOffset, int virtualBaseOffset) implements TypeData {}

    record VirtualFunctionTablePointerType(TypeIndex table) implements TypeData {}

    record ProcedureType(TypeIndex returnType, FunctionAttributes attributes,
                         int parameterCount, TypeIndex argumentList) implements TypeData {}

    record PointerType(TypeIndex underlyingType, PointerAttributes attributes,
                       TypeIndex containingClass) implements TypeData {}

    record ModifierType(TypeIndex underlyingType, boolean constant,
                        boolean volatile_, boolean unaligned) implements TypeData {}

    record EnumerationType(int count, TypeProperties properties, TypeIndex underlyingType,
                           TypeIndex fields, RawString name, RawString uniqueName) implements TypeData {}

    record EnumerateType(FieldAttributes attributes, Variant value, RawString name) implements TypeData {}

    record ArrayType(TypeIndex elementType, TypeIndex indexingType,
                     Integer stride, List<Integer> dimensions) implements TypeData {}

    record UnionType(int count, TypeProperties properties, TypeIndex fields,
                     long size, RawString name, RawString uniqueName) implements TypeData {}

    record BitfieldType(TypeIndex underlyingType, int length, int position) implements TypeData {}

    record FieldList(List<TypeData> fields, TypeIndex continuation) implements TypeData {}

    record ArgumentList(List<TypeIndex> arguments) implements TypeData {}

    record MethodListEntry(FieldAttributes attributes, TypeIndex methodType, Integer vtableOffset) {}

    record MethodList(List<MethodListEntry> methods) implements TypeData {}

    enum VTableSlotKind {
        NEAR16, FAR16, THIN, OUTER, META, NEAR32, FAR32, UNUSED;

        public static VTableSlotKind fromNibble(int n) {
            return switch (n & 0xF) {
                case 0x0 -> NEAR16;
                case 0x1 -> FAR16;
                case 0x2 -> THIN;
                case 0x3 -> OUTER;
                case 0x4 -> META;
                case 0x5 -> NEAR32;
                case 0x6 -> FAR32;
                case 0x7 -> UNUSED;
                default -> UNUSED;
            };
        }
    }

    record VTableShape(List<VTableSlotKind> descriptors) implements TypeData {}

    record VTable(TypeIndex owner, TypeIndex baseVtable, int offsetInObjectLayout,
                  List<RawString> methodNames) implements TypeData {}
}
