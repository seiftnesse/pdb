package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.IdIndex;
import pl.seiftnesse.pdb.common.ItemIndex;
import pl.seiftnesse.pdb.common.LocalIndex;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.StringRef;
import pl.seiftnesse.pdb.common.TypeIndex;

import java.util.ArrayList;
import java.util.List;

public final class CrossModuleImports {

    private final List<Module> modules;

    private CrossModuleImports(List<Module> modules) {
        this.modules = modules;
    }

    public static CrossModuleImports empty() {
        return new CrossModuleImports(List.of());
    }

    public static CrossModuleImports parse(byte[] data) throws PdbException {
        return parse(data, 0, data.length);
    }

    public static CrossModuleImports parse(byte[] data, int offset, int length) throws PdbException {
        DebugSubsectionIterator iter = new DebugSubsectionIterator(data, offset, length);
        DebugSubsection sub;
        while ((sub = iter.next()) != null) {
            if (sub.kind() == DebugSubsectionKind.CROSS_SCOPE_IMPORTS) {
                return parseSection(sub.data(), sub.offset(), sub.length());
            }
        }
        return empty();
    }

    static CrossModuleImports parseSection(byte[] data, int offset, int length) throws PdbException {
        ParseBuffer buf = new ParseBuffer(data, offset, length);
        List<Module> modules = new ArrayList<>();
        while (!buf.isEmpty()) {
            ModuleRef name = new ModuleRef(new StringRef(buf.parseU32()));
            int count = buf.parseU32();
            int[] imports = new int[count];
            for (int i = 0; i < count; i++) {
                imports[i] = buf.parseU32();
            }
            modules.add(new Module(name, imports));
        }
        return new CrossModuleImports(modules);
    }

    public <I extends ItemIndex> CrossModuleRef<I> resolveImport(I index, java.util.function.IntFunction<I> ctor) throws PdbException {
        int raw = index.value();
        if (!index.isCrossModule()) {
            throw PdbException.notCrossModule(raw);
        }
        int moduleIndex = (raw >>> 20) & 0x7FF;
        int importIndex = raw & 0x000F_FFFF;
        if (moduleIndex >= modules.size()) {
            throw PdbException.crossModuleRefNotFound(raw);
        }
        Module m = modules.get(moduleIndex);
        if (importIndex >= m.imports.length) {
            throw PdbException.crossModuleRefNotFound(raw);
        }
        I local = ctor.apply(m.imports[importIndex]);
        return new CrossModuleRef<>(m.name, new LocalIndex<>(local));
    }

    public CrossModuleRef<TypeIndex> resolveTypeImport(TypeIndex index) throws PdbException {
        return resolveImport(index, TypeIndex::new);
    }

    public CrossModuleRef<IdIndex> resolveIdImport(IdIndex index) throws PdbException {
        return resolveImport(index, IdIndex::new);
    }

    record Module(ModuleRef name, int[] imports) {}
}
