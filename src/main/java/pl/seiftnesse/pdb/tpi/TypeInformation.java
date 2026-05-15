package pl.seiftnesse.pdb.tpi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.TypeIndex;
import pl.seiftnesse.pdb.msf.Stream;

public final class TypeInformation extends ItemInformation<TypeIndex, TypeData> {

    private TypeInformation(Stream stream, TpiHeader header) {
        super(stream, header, TypeIndex::new, TypeInformation::parseOne);
    }

    public static TypeInformation parse(Stream stream) throws PdbException {
        ParseBuffer buf = stream.parseBuffer();
        TpiHeader header = TpiHeader.parse(buf);
        return new TypeInformation(stream, header);
    }

    private static TypeData parseOne(TypeIndex index, ParseBuffer buf) throws PdbException {
        if (index.value() < 0x1000) {
            return PrimitiveType.ofIndex(index);
        }
        return TypeDataParser.parse(buf);
    }
}
