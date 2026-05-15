package pl.seiftnesse.pdb.omap;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.msf.Stream;

public final class OmapTable {

    private final OmapRecord[] records;

    private OmapTable(OmapRecord[] records) {
        this.records = records;
    }

    public static OmapTable parse(Stream stream) throws PdbException {
        byte[] data = stream.asBytes();
        if (data.length % 8 != 0) {
            throw PdbException.invalidStreamLength("OMAP");
        }
        OmapRecord[] records = new OmapRecord[data.length / 8];
        ParseBuffer buf = new ParseBuffer(data);
        for (int i = 0; i < records.length; i++) {
            int src = buf.parseU32();
            int tgt = buf.parseU32();
            records[i] = new OmapRecord(src, tgt);
        }
        return new OmapTable(records);
    }

    public OmapRecord[] records() {
        return records;
    }

    public Integer lookup(int sourceAddress) {
        int idx = binarySearchSource(sourceAddress);
        if (idx < 0) {
            int ins = -idx - 1;
            if (ins == 0) return null;
            idx = ins - 1;
        }
        OmapRecord r = records[idx];
        if (r.targetAddress() == 0) return null;
        return r.translate(sourceAddress);
    }

    RangeIter lookupRange(int start, int end) {
        if (Integer.compareUnsigned(end, start) <= 0) {
            return RangeIter.empty();
        }
        int idx = binarySearchSource(start);
        OmapRecord record;
        int nextIdx;
        if (idx >= 0) {
            record = records[idx];
            nextIdx = idx + 1;
        } else {
            int ins = -idx - 1;
            if (ins == 0) {
                record = new OmapRecord(0, 0);
                nextIdx = 0;
            } else {
                record = records[ins - 1];
                nextIdx = ins;
            }
        }
        return RangeIter.forLookup(records, nextIdx, record, start, end);
    }

    private int binarySearchSource(int sourceAddress) {
        int lo = 0;
        int hi = records.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = Integer.compareUnsigned(records[mid].sourceAddress(), sourceAddress);
            if (cmp < 0) lo = mid + 1;
            else if (cmp > 0) hi = mid - 1;
            else return mid;
        }
        return -(lo + 1);
    }
}
