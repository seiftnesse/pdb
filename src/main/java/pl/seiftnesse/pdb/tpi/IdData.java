package pl.seiftnesse.pdb.tpi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.IdIndex;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.RawString;
import pl.seiftnesse.pdb.common.StringRef;
import pl.seiftnesse.pdb.common.TypeIndex;

import java.util.ArrayList;
import java.util.List;

import static pl.seiftnesse.pdb.tpi.Constants.*;

public sealed interface IdData permits
        IdData.Function,
        IdData.MemberFunction,
        IdData.BuildInfo,
        IdData.StringList,
        IdData.StringId,
        IdData.UserDefinedTypeSource {

    record Function(IdIndex scope, TypeIndex functionType, RawString name) implements IdData {}

    record MemberFunction(TypeIndex parent, TypeIndex functionType, RawString name) implements IdData {}

    record BuildInfo(List<IdIndex> arguments) implements IdData {}

    record StringList(List<TypeIndex> substrings) implements IdData {}

    record StringId(IdIndex substrings, RawString name) implements IdData {}

    sealed interface UserDefinedTypeSourceFileRef permits LocalRef, RemoteRef {}

    record LocalRef(IdIndex index) implements UserDefinedTypeSourceFileRef {}

    record RemoteRef(int module, StringRef stringRef) implements UserDefinedTypeSourceFileRef {}

    record UserDefinedTypeSource(TypeIndex udt, UserDefinedTypeSourceFileRef sourceFile, int line) implements IdData {}

    static IdData parse(ParseBuffer buf) throws PdbException {
        int leaf = buf.parseU16();
        return switch (leaf) {
            case LF_FUNC_ID -> new Function(
                    parseOptionalIdIndex(buf),
                    new TypeIndex(buf.parseU32()),
                    parseString(leaf, buf));
            case LF_MFUNC_ID -> new MemberFunction(
                    new TypeIndex(buf.parseU32()),
                    new TypeIndex(buf.parseU32()),
                    parseString(leaf, buf));
            case LF_BUILDINFO -> {
                int count = buf.parseU16();
                List<IdIndex> args = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    args.add(new IdIndex(buf.parseU32()));
                }
                yield new BuildInfo(args);
            }
            case LF_SUBSTR_LIST -> {
                int count = buf.parseU32();
                List<TypeIndex> subs = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    subs.add(new TypeIndex(buf.parseU32()));
                }
                yield new StringList(subs);
            }
            case LF_STRING_ID -> new StringId(parseOptionalIdIndex(buf), parseString(leaf, buf));
            case LF_UDT_SRC_LINE, LF_UDT_MOD_SRC_LINE -> {
                TypeIndex udt = new TypeIndex(buf.parseU32());
                int fileId = buf.parseU32();
                int line = buf.parseU32();
                UserDefinedTypeSourceFileRef ref = (leaf == LF_UDT_SRC_LINE)
                        ? new LocalRef(new IdIndex(fileId))
                        : new RemoteRef(buf.parseU16(), new StringRef(fileId));
                yield new UserDefinedTypeSource(udt, ref, line);
            }
            default -> throw PdbException.unimplementedTypeKind(leaf);
        };
    }

    private static IdIndex parseOptionalIdIndex(ParseBuffer buf) throws PdbException {
        int v = buf.parseU32();
        return v == 0 ? null : new IdIndex(v);
    }

    private static RawString parseString(int leaf, ParseBuffer buf) throws PdbException {
        if (leaf > LF_ST_MAX) {
            return buf.parseCString();
        }
        return buf.parseU8PascalString();
    }
}
