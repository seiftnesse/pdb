package pl.seiftnesse.pdb.pdbi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.RawString;
import pl.seiftnesse.pdb.common.StreamIndex;
import pl.seiftnesse.pdb.dbi.HeaderVersion;
import pl.seiftnesse.pdb.msf.Stream;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class PdbInformation {

    private final HeaderVersion version;
    private final int signature;
    private final int age;
    private final UUID guid;
    private final int namesSize;
    private final int namesOffset;
    private final Stream stream;

    private PdbInformation(HeaderVersion version, int signature, int age, UUID guid,
                           int namesSize, int namesOffset, Stream stream) {
        this.version = version;
        this.signature = signature;
        this.age = age;
        this.guid = guid;
        this.namesSize = namesSize;
        this.namesOffset = namesOffset;
        this.stream = stream;
    }

    public HeaderVersion version() { return version; }
    public int signature() { return signature; }
    public int age() { return age; }
    public UUID guid() { return guid; }

    public static PdbInformation parse(Stream stream) throws PdbException {
        ParseBuffer buf = stream.parseBuffer();
        HeaderVersion version = HeaderVersion.fromRaw(buf.parseU32());
        int signature = buf.parseU32();
        int age = buf.parseU32();
        long d1 = buf.parseU32AsLong();
        int d2 = buf.parseU16();
        int d3 = buf.parseU16();
        byte[] tail = buf.take(8);
        UUID guid = guidFromFields(d1, d2, d3, tail);
        int namesSize = buf.parseU32();
        int namesOffset = buf.position();
        return new PdbInformation(version, signature, age, guid, namesSize, namesOffset, stream);
    }

    private static UUID guidFromFields(long d1, int d2, int d3, byte[] tail) {
        long msb = ((d1 & 0xFFFF_FFFFL) << 32)
                | ((long) (d2 & 0xFFFF) << 16)
                | (d3 & 0xFFFF);
        long lsb = 0L;
        for (int i = 0; i < 8; i++) {
            lsb = (lsb << 8) | (tail[i] & 0xFFL);
        }
        return new UUID(msb, lsb);
    }

    public List<StreamName> streamNames() throws PdbException {
        List<StreamName> names = new ArrayList<>();
        ParseBuffer buf = stream.parseBuffer();
        buf.take(namesOffset + namesSize);
        int count = buf.parseU32();
        buf.parseU32();
        int okWords = buf.parseU32();
        buf.take(okWords * 4);
        int deletedWords = buf.parseU32();
        buf.take(deletedWords * 4);

        byte[] streamBytes = stream.asBytes();
        ParseBuffer namesReader = new ParseBuffer(streamBytes, namesOffset, namesSize);

        for (int i = 0; i < count; i++) {
            int nameOffset = buf.parseU32();
            StreamIndex streamId = new StreamIndex(buf.parseU32());
            ParseBuffer s = new ParseBuffer(streamBytes,
                    namesOffset + nameOffset, namesSize - nameOffset);
            RawString name = s.parseCString();
            names.add(new StreamName(name, streamId));
        }
        return names;
    }

    public static final int FEATURE_MINI_PDB = 0x494E494D;
    public static final int FEATURE_VC110 = 0x20091201;
    public static final int FEATURE_VC140 = 0x20140508;
    public static final int FEATURE_NO_TYPE_MERGE = 0x4D544F4E;

    public List<Integer> featureCodes() throws PdbException {
        ParseBuffer buf = stream.parseBuffer();
        buf.take(namesOffset + namesSize);
        int count = buf.parseU32();
        buf.parseU32();
        int okWords = buf.parseU32();
        buf.take(okWords * 4);
        int deletedWords = buf.parseU32();
        buf.take(deletedWords * 4);
        for (int i = 0; i < count; i++) {
            buf.parseU32();
            buf.parseU32();
        }
        List<Integer> codes = new ArrayList<>();
        while (buf.length() >= 4) {
            codes.add(buf.parseU32());
        }
        return codes;
    }

    public boolean isMiniPdb() throws PdbException {
        for (int c : featureCodes()) {
            if (c == FEATURE_MINI_PDB) return true;
        }
        return false;
    }
}
