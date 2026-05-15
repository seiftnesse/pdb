package pl.seiftnesse.pdb.globals;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.PdbInternalSectionOffset;
import pl.seiftnesse.pdb.common.RawString;
import pl.seiftnesse.pdb.msf.Stream;
import pl.seiftnesse.pdb.symbol.Symbol;
import pl.seiftnesse.pdb.symbol.SymbolData;
import pl.seiftnesse.pdb.symbol.SymbolTable;

public final class PublicSymbolIndex {

    public record Header(int nameTableSize, int addrTableSize, int numThunks,
                         int thunkSize, int thunkTableSection, int thunkTableOffset,
                         int numSections) {}

    private static final int HEADER_SIZE = 28;

    private final Header header;
    private final NameTable nameTable;
    private final int[] addressMap;
    private final SymbolTable gss;

    private PublicSymbolIndex(Header header, NameTable nameTable, int[] addressMap, SymbolTable gss) {
        this.header = header;
        this.nameTable = nameTable;
        this.addressMap = addressMap;
        this.gss = gss;
    }

    public static PublicSymbolIndex empty(SymbolTable gss, int numBuckets) {
        return new PublicSymbolIndex(
                new Header(0, 0, 0, 0, 0, 0, 0),
                NameTable.empty(numBuckets),
                new int[0],
                gss);
    }

    public static PublicSymbolIndex parse(Stream stream, int numBuckets, SymbolTable gss)
            throws PdbException {
        ParseBuffer buf = stream.parseBuffer();
        if (buf.length() == 0) return empty(gss, numBuckets);

        int nameTableSize = buf.parseU32();
        int addrTableSize = buf.parseU32();
        int numThunks = buf.parseU32();
        int thunkSize = buf.parseU32();
        int thunkTableSection = buf.parseU16();
        buf.parseU16();
        int thunkTableOffset = buf.parseU32();
        int numSections = buf.parseU32();
        Header header = new Header(nameTableSize, addrTableSize, numThunks, thunkSize,
                thunkTableSection, thunkTableOffset, numSections);

        ParseBuffer nameTableBuf = buf.subView(nameTableSize);
        NameTable nameTable = NameTable.parse(nameTableBuf, numBuckets);

        ParseBuffer addrBuf = buf.subView(addrTableSize);
        int count = addrTableSize / 4;
        int[] addrMap = new int[count];
        for (int i = 0; i < count; i++) {
            addrMap[i] = addrBuf.parseU32();
        }

        return new PublicSymbolIndex(header, nameTable, addrMap, gss);
    }

    public Header header() { return header; }
    public NameTable nameTable() { return nameTable; }
    public int addressMapSize() { return addressMap.length; }

    public SymbolData.PublicSymbol findByName(String name) throws PdbException {
        return findByName(RawString.of(name));
    }

    public SymbolData.PublicSymbol findByName(RawString name) throws PdbException {
        NameTable.HashRecord[] records = nameTable.recordsForName(name);
        byte[] needle = name.asBytes();
        for (NameTable.HashRecord rec : records) {
            if (rec.symbolOffsetPlusOne() <= 0) continue;
            Symbol sym = gss.findAt(rec.symbolOffsetPlusOne() - 1);
            if (sym == null) continue;
            SymbolData data;
            try {
                data = sym.parse();
            } catch (PdbException ignored) {
                continue;
            }
            if (!(data instanceof SymbolData.PublicSymbol pub)) continue;
            RawString symName = pub.name();
            if (symName != null && symName.equalsIgnoreAsciiCase(needle)) {
                return pub;
            }
        }
        return null;
    }

    public SymbolData.PublicSymbol findByOffset(int section, int offset) throws PdbException {
        int lo = 0;
        int hi = addressMap.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            Symbol sym = gss.findAt(addressMap[mid]);
            if (sym == null) {
                lo = mid + 1;
                continue;
            }
            SymbolData data;
            try {
                data = sym.parse();
            } catch (PdbException ignored) {
                lo = mid + 1;
                continue;
            }
            if (!(data instanceof SymbolData.PublicSymbol pub)) {
                lo = mid + 1;
                continue;
            }
            PdbInternalSectionOffset midOff = pub.offset();
            int cmpSection = Integer.compareUnsigned(section, midOff.section());
            if (cmpSection < 0) {
                hi = mid;
            } else if (cmpSection > 0) {
                lo = mid + 1;
            } else {
                int cmpOffset = Integer.compareUnsigned(offset, midOff.offset());
                if (cmpOffset < 0) hi = mid;
                else if (cmpOffset > 0) lo = mid + 1;
                else return pub;
            }
        }
        return null;
    }

    public SymbolData.PublicSymbol findByOffset(PdbInternalSectionOffset target) throws PdbException {
        return findByOffset(target.section(), target.offset());
    }
}
