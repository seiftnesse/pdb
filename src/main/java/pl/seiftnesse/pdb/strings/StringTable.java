package pl.seiftnesse.pdb.strings;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.RawString;
import pl.seiftnesse.pdb.common.StringRef;
import pl.seiftnesse.pdb.msf.Stream;

public final class StringTable {

    private static final int PDB_NMT_HDR = 0xEFFE_EFFE;
    private static final int HEADER_SIZE = 12;

    private final int magic;
    private final int hashVersion;
    private final int namesSize;
    private final Stream stream;

    private StringTable(int magic, int hashVersion, int namesSize, Stream stream) {
        this.magic = magic;
        this.hashVersion = hashVersion;
        this.namesSize = namesSize;
        this.stream = stream;
    }

    public static StringTable parse(Stream stream) throws PdbException {
        ParseBuffer buf = stream.parseBuffer();
        int magic = buf.parseU32();
        int hashVersion = buf.parseU32();
        int namesSize = buf.parseU32();
        if (magic != PDB_NMT_HDR) {
            throw PdbException.unimplemented("invalid string table signature");
        }
        if (buf.length() < namesSize) {
            throw PdbException.eof();
        }
        if (hashVersion != 1 && hashVersion != 2) {
            throw PdbException.unimplemented("unknown string table hash version");
        }
        return new StringTable(magic, hashVersion, namesSize, stream);
    }

    public RawString get(StringRef ref) throws PdbException {
        int offset = ref.value();
        if (Integer.compareUnsigned(offset, namesSize) >= 0) {
            throw PdbException.eof();
        }
        byte[] data = stream.asBytes();
        int start = HEADER_SIZE + offset;
        int end = HEADER_SIZE + namesSize;
        if (start > end || end > data.length) {
            throw PdbException.eof();
        }
        ParseBuffer pb = new ParseBuffer(data, start, end - start);
        return pb.parseCString();
    }

    public int hashVersion() {
        return hashVersion;
    }
}
