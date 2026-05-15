package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.PdbIterator;
import pl.seiftnesse.pdb.common.IdIndex;
import pl.seiftnesse.pdb.common.ItemIndex;
import pl.seiftnesse.pdb.common.LocalIndex;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.TypeIndex;

public final class CrossModuleExports {

    private final int[] locals;
    private final int[] globals;

    private CrossModuleExports(int[] locals, int[] globals) {
        this.locals = locals;
        this.globals = globals;
    }

    public static CrossModuleExports empty() {
        return new CrossModuleExports(new int[0], new int[0]);
    }

    public static CrossModuleExports parse(byte[] data) throws PdbException {
        return parse(data, 0, data.length);
    }

    public static CrossModuleExports parse(byte[] data, int offset, int length) throws PdbException {
        DebugSubsectionIterator iter = new DebugSubsectionIterator(data, offset, length);
        DebugSubsection sub;
        while ((sub = iter.next()) != null) {
            if (sub.kind() == DebugSubsectionKind.CROSS_SCOPE_EXPORTS) {
                return parseSection(sub.data(), sub.offset(), sub.length());
            }
        }
        return empty();
    }

    static CrossModuleExports parseSection(byte[] data, int offset, int length) throws PdbException {
        if (length % 8 != 0) {
            throw PdbException.invalidStreamLength("DebugCrossScopeExportsSubsection");
        }
        int count = length / 8;
        int[] locals = new int[count];
        int[] globals = new int[count];
        ParseBuffer buf = new ParseBuffer(data, offset, length);
        for (int i = 0; i < count; i++) {
            locals[i] = buf.parseU32();
            globals[i] = buf.parseU32();
        }
        return new CrossModuleExports(locals, globals);
    }

    public int len() {
        return locals.length;
    }

    public boolean isEmpty() {
        return locals.length == 0;
    }

    public PdbIterator<CrossModuleExport> exports() {
        return new Iter(0);
    }

    public <I extends ItemIndex> I resolveImport(LocalIndex<I> localIndex, java.util.function.IntFunction<I> ctor) {
        int local = localIndex.inner().value();
        int lo = 0;
        int hi = locals.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = Integer.compareUnsigned(locals[mid], local);
            if (cmp < 0) lo = mid + 1;
            else if (cmp > 0) hi = mid - 1;
            else return ctor.apply(globals[mid]);
        }
        return null;
    }

    public TypeIndex resolveTypeImport(LocalIndex<TypeIndex> local) {
        return resolveImport(local, TypeIndex::new);
    }

    public IdIndex resolveIdImport(LocalIndex<IdIndex> local) {
        return resolveImport(local, IdIndex::new);
    }

    private final class Iter implements PdbIterator<CrossModuleExport> {

        private int idx;

        Iter(int start) {
            this.idx = start;
        }

        @Override
        public CrossModuleExport next() throws PdbException {
            if (idx >= locals.length) return null;
            int local = locals[idx];
            int global = globals[idx++];
            if ((local & 0x8000_0000) != 0) {
                return new CrossModuleExport.IdExport(
                        new LocalIndex<>(new IdIndex(local)), new IdIndex(global));
            }
            return new CrossModuleExport.TypeExport(
                    new LocalIndex<>(new TypeIndex(local)), new TypeIndex(global));
        }
    }
}
