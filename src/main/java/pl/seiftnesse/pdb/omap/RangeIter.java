package pl.seiftnesse.pdb.omap;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.PdbIterator;

final class RangeIter implements PdbIterator<RawRange> {

    private final OmapRecord[] records;
    private int recordIdx;
    private OmapRecord record;
    private int addr;
    private final int end;

    private RangeIter(OmapRecord[] records, int recordIdx, OmapRecord record, int addr, int end) {
        this.records = records;
        this.recordIdx = recordIdx;
        this.record = record;
        this.addr = addr;
        this.end = end;
    }

    static RangeIter empty() {
        return new RangeIter(new OmapRecord[0], 0, new OmapRecord(0, 0), 0, 0);
    }

    static RangeIter identity(int start, int end) {
        return new RangeIter(new OmapRecord[0], 0, new OmapRecord(start, start), start, end);
    }

    static RangeIter forLookup(OmapRecord[] records, int recordIdx, OmapRecord record, int start, int end) {
        return new RangeIter(records, recordIdx, record, start, end);
    }

    @Override
    public RawRange next() throws PdbException {
        while (Integer.compareUnsigned(addr, end) < 0) {
            OmapRecord nextRecord;
            if (recordIdx < records.length) {
                nextRecord = records[recordIdx++];
            } else {
                nextRecord = new OmapRecord(end, 0);
            }

            int subEnd = Integer.compareUnsigned(nextRecord.sourceAddress(), end) < 0
                    ? nextRecord.sourceAddress()
                    : end;
            int subStart = addr;
            addr = subEnd;
            OmapRecord lastRecord = record;
            record = nextRecord;

            if (Integer.compareUnsigned(subStart, subEnd) >= 0 || lastRecord.targetAddress() == 0) {
                continue;
            }

            return new RawRange(lastRecord.translate(subStart), lastRecord.translate(subEnd));
        }
        return null;
    }
}
