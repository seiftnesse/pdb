package pl.seiftnesse.pdb;

import org.junit.jupiter.api.Test;
import pl.seiftnesse.pdb.common.TypeIndex;
import pl.seiftnesse.pdb.tpi.Item;
import pl.seiftnesse.pdb.tpi.ItemFinder;
import pl.seiftnesse.pdb.tpi.ItemIter;
import pl.seiftnesse.pdb.tpi.TypeData;
import pl.seiftnesse.pdb.tpi.TypeInformation;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TypeInformationTest {

    @Test
    void iteration() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            TypeInformation tpi = pdb.typeInformation();
            int len = tpi.len();

            int count = 0;
            int lastIndex = 4095;
            ItemIter<TypeIndex, TypeData> iter = tpi.iter();
            Item<TypeIndex, TypeData> typ;
            while ((typ = iter.next()) != null) {
                assertEquals(lastIndex + 1, typ.index().value());
                lastIndex = typ.index().value();
                count++;
            }
            assertEquals(len, count);
        }
    }

    @Test
    void typeFinder() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            TypeInformation tpi = pdb.typeInformation();
            ItemFinder<TypeIndex, TypeData> finder = tpi.finder();
            Map<TypeIndex, Integer> indices = new HashMap<>();

            assertEquals(4096 >> 3, finder.maxIndex().value() >> 3);

            ItemIter<TypeIndex, TypeData> iter = tpi.iter();
            Item<TypeIndex, TypeData> typ;
            while ((typ = iter.next()) != null) {
                assertEquals(typ.index().value() >> 3, finder.maxIndex().value() >> 3);
                finder.update(iter);
                indices.put(typ.index(), typ.rawKind());
            }

            for (Map.Entry<TypeIndex, Integer> e : indices.entrySet()) {
                Item<TypeIndex, TypeData> found = finder.find(e.getKey());
                assertNotNull(found);
                assertEquals(e.getValue(), found.rawKind(),
                        "raw kind mismatch for " + e.getKey());
            }
        }
    }

    @Test
    void findClasses() throws Exception {
        try (Pdb pdb = Fixtures.openFoo()) {
            TypeInformation tpi = pdb.typeInformation();
            ItemFinder<TypeIndex, TypeData> finder = tpi.finder();

            int classesWithFields = 0;
            ItemIter<TypeIndex, TypeData> iter = tpi.iter();
            Item<TypeIndex, TypeData> typ;
            while ((typ = iter.next()) != null) {
                finder.update(iter);

                TypeData td;
                try {
                    td = typ.parse();
                } catch (PdbException e) {
                    if (e.kind() == PdbException.Kind.UNIMPLEMENTED_TYPE_KIND) continue;
                    throw e;
                }

                if (td instanceof TypeData.ClassType cls && cls.fields() != null) {
                    classesWithFields++;
                    TypeData fields;
                    try {
                        fields = finder.find(cls.fields()).parse();
                    } catch (PdbException e) {
                        if (e.kind() == PdbException.Kind.UNIMPLEMENTED_TYPE_KIND) continue;
                        throw e;
                    }
                    if (!(fields instanceof TypeData.FieldList)) {
                        throw new AssertionError("expected FieldList for " + cls.name()
                                + ", got " + fields.getClass().getSimpleName());
                    }
                }
            }
            org.junit.jupiter.api.Assertions.assertTrue(classesWithFields > 0,
                    "expected at least one class with fields");
        }
    }
}
