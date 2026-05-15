package pl.seiftnesse.pdb.globals;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.Hash;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.RawString;
import pl.seiftnesse.pdb.msf.Stream;

public final class NameTable {

    private static final int GSI_HASH_HEADER_SIGNATURE = 0xFFFF_FFFF;
    private static final int GSI_HASH_HEADER_VERSION = 0xeffe0000 + 19990810;
    private static final int HASH_RECORD_CALC_LEN = 12;
    private static final int HASH_RECORD_DISK_LEN = 8;
    public static final int DEFAULT_NUM_BUCKETS = 0x1000;
    public static final int MINI_PDB_NUM_BUCKETS = 0x3FFFF;

    public record HashRecord(int symbolOffsetPlusOne, int refCount) {}

    private final int numBuckets;
    private final HashRecord[] hashRecords;
    private final int[] bucketStarts;

    private NameTable(int numBuckets, HashRecord[] hashRecords, int[] bucketStarts) {
        this.numBuckets = numBuckets;
        this.hashRecords = hashRecords;
        this.bucketStarts = bucketStarts;
    }

    public static NameTable empty(int numBuckets) {
        int[] starts = new int[numBuckets + 1];
        return new NameTable(numBuckets, new HashRecord[0], starts);
    }

    public static NameTable parse(Stream stream, int numBuckets) throws PdbException {
        return parse(stream.parseBuffer(), numBuckets);
    }

    public static NameTable parse(ParseBuffer buf, int numBuckets) throws PdbException {
        if (buf.length() == 0) return empty(numBuckets);

        int signature = buf.parseU32();
        int version = buf.parseU32();
        int hashRecordsSize = buf.parseU32();
        int bucketsSize = buf.parseU32();

        if (signature != GSI_HASH_HEADER_SIGNATURE || version != GSI_HASH_HEADER_VERSION) {
            throw PdbException.unimplemented("old-style GSI/PSI hash table");
        }

        if (hashRecordsSize % HASH_RECORD_DISK_LEN != 0) {
            throw PdbException.unimplemented("malformed hash records section");
        }

        int numHashRecords = hashRecordsSize / HASH_RECORD_DISK_LEN;
        HashRecord[] records = new HashRecord[numHashRecords];
        for (int i = 0; i < numHashRecords; i++) {
            int off = buf.parseI32();
            int cref = buf.parseI32();
            records[i] = new HashRecord(off, cref);
        }

        ParseBuffer bucketsBuf = buf.subView(bucketsSize);
        int[] starts = expandBuckets(bucketsBuf, numBuckets, numHashRecords);

        return new NameTable(numBuckets, records, starts);
    }

    private static int[] expandBuckets(ParseBuffer buf, int numBuckets, int numHashRecords)
            throws PdbException {
        int bitmapU32s = (numBuckets + 1 + 31) / 32;
        int bitmapBytes = bitmapU32s * 4;
        byte[] bitmap = new byte[bitmapBytes];
        for (int i = 0; i < bitmapBytes; i++) bitmap[i] = (byte) buf.parseU8();

        int[] starts = new int[numBuckets + 1];
        int writeIdx = 0;
        for (int bucket = 0; bucket < numBuckets; bucket++) {
            boolean nonEmpty = (bitmap[bucket >>> 3] & (1 << (bucket & 7))) != 0;
            if (nonEmpty) {
                int rawOff = buf.parseI32();
                if (rawOff < 0 || rawOff % HASH_RECORD_CALC_LEN != 0) {
                    throw PdbException.unimplemented("invalid hash bucket offset");
                }
                int offset = rawOff / HASH_RECORD_CALC_LEN;
                while (writeIdx < bucket) {
                    starts[writeIdx++] = offset;
                }
                starts[writeIdx++] = offset;
            }
        }
        while (writeIdx <= numBuckets) {
            starts[writeIdx++] = numHashRecords;
        }
        return starts;
    }

    public int numBuckets() { return numBuckets; }

    public int numRecords() { return hashRecords.length; }

    public HashRecord[] recordsForBucket(int bucket) {
        int start = bucketStarts[bucket];
        int end = bucketStarts[bucket + 1];
        HashRecord[] result = new HashRecord[end - start];
        System.arraycopy(hashRecords, start, result, 0, end - start);
        return result;
    }

    public int bucketForName(RawString name) {
        if (numBuckets == 0) return 0;
        return Hash.hashModU32(name, numBuckets);
    }

    public HashRecord[] recordsForName(RawString name) {
        if (bucketStarts.length <= 1) return new HashRecord[0];
        int bucket = bucketForName(name);
        return recordsForBucket(bucket);
    }
}
