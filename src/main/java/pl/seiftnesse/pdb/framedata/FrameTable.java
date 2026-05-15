package pl.seiftnesse.pdb.framedata;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.PdbIterator;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.PdbInternalRva;
import pl.seiftnesse.pdb.common.StringRef;
import pl.seiftnesse.pdb.msf.Stream;

public final class FrameTable {

    private static final int OLD_RECORD_SIZE = 16;
    private static final int NEW_RECORD_SIZE = 32;

    private final byte[] oldData;
    private final byte[] newData;
    private final int oldCount;
    private final int newCount;

    private FrameTable(byte[] oldData, byte[] newData) {
        this.oldData = oldData;
        this.newData = newData;
        this.oldCount = oldData == null ? 0 : oldData.length / OLD_RECORD_SIZE;
        this.newCount = newData == null ? 0 : newData.length / NEW_RECORD_SIZE;
    }

    public static FrameTable parse(Stream oldStream, Stream newStream) throws PdbException {
        byte[] oldData = null;
        byte[] newData = null;
        if (oldStream != null) {
            byte[] data = oldStream.asBytes();
            if (data.length % OLD_RECORD_SIZE != 0) {
                throw PdbException.invalidStreamLength("FrameData");
            }
            oldData = data;
        }
        if (newStream != null) {
            byte[] data = newStream.asBytes();
            if (data.length % NEW_RECORD_SIZE != 0) {
                throw PdbException.invalidStreamLength("FPO");
            }
            newData = data;
        }
        return new FrameTable(oldData, newData);
    }

    public boolean isEmpty() {
        return oldCount == 0 && newCount == 0;
    }

    public PdbIterator<FrameData> iter() {
        return new FrameDataIterator(0, 0);
    }

    public PdbIterator<FrameData> iterAt(PdbInternalRva rva) {
        int oldIdx = binarySearchOld(rva.value());
        int newIdx = binarySearchNew(rva.value());
        return new FrameDataIterator(oldIdx, newIdx);
    }

    private int binarySearchOld(int rva) {
        int lo = 0;
        int hi = oldCount - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = Integer.compareUnsigned(oldCodeStart(mid), rva);
            if (cmp < 0) lo = mid + 1;
            else if (cmp > 0) hi = mid - 1;
            else return mid;
        }
        int ins = lo;
        if (ins > 0 && containsOld(ins - 1, rva)) return ins - 1;
        return ins;
    }

    private int binarySearchNew(int rva) {
        int lo = 0;
        int hi = newCount - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = Integer.compareUnsigned(newCodeStart(mid), rva);
            if (cmp < 0) lo = mid + 1;
            else if (cmp > 0) hi = mid - 1;
            else return mid;
        }
        int ins = lo;
        if (ins > 0 && containsNew(ins - 1, rva)) return ins - 1;
        return ins;
    }

    private boolean containsOld(int i, int rva) {
        int start = oldCodeStart(i);
        int size = oldCodeSize(i);
        return Integer.compareUnsigned(rva, start) >= 0
                && Integer.compareUnsigned(rva, start + size) < 0;
    }

    private boolean containsNew(int i, int rva) {
        int start = newCodeStart(i);
        int size = newCodeSize(i);
        return Integer.compareUnsigned(rva, start) >= 0
                && Integer.compareUnsigned(rva, start + size) < 0;
    }

    private int oldCodeStart(int i) {
        return readU32(oldData, i * OLD_RECORD_SIZE);
    }

    private int oldCodeSize(int i) {
        return readU32(oldData, i * OLD_RECORD_SIZE + 4);
    }

    private int newCodeStart(int i) {
        return readU32(newData, i * NEW_RECORD_SIZE);
    }

    private int newCodeSize(int i) {
        return readU32(newData, i * NEW_RECORD_SIZE + 4);
    }

    private static int readU32(byte[] data, int off) {
        return (data[off] & 0xFF) | ((data[off + 1] & 0xFF) << 8)
                | ((data[off + 2] & 0xFF) << 16) | ((data[off + 3] & 0xFF) << 24);
    }

    private FrameData parseOld(int i) throws PdbException {
        ParseBuffer buf = new ParseBuffer(oldData, i * OLD_RECORD_SIZE, OLD_RECORD_SIZE);
        int codeStart = buf.parseU32();
        int codeSize = buf.parseU32();
        int localsSize = buf.parseU32();
        int paramsSize = buf.parseU16();
        int attributes = buf.parseU16();
        int prolog = attributes & 0xF;
        int saved = (attributes >> 8) & 0x7;
        boolean hasSeh = (attributes & 0x200) != 0;
        boolean usesBp = (attributes & 0x400) != 0;
        FrameType ft = FrameType.fromRaw(attributes >> 14);
        return new FrameData(
                ft,
                new PdbInternalRva(codeStart),
                codeSize,
                localsSize * 4,
                paramsSize * 4,
                prolog,
                saved * 4,
                null,
                hasSeh,
                false,
                false,
                usesBp,
                null
        );
    }

    private FrameData parseNew(int i) throws PdbException {
        ParseBuffer buf = new ParseBuffer(newData, i * NEW_RECORD_SIZE, NEW_RECORD_SIZE);
        int codeStart = buf.parseU32();
        int codeSize = buf.parseU32();
        int locals = buf.parseU32();
        int params = buf.parseU32();
        int maxStack = buf.parseU32();
        int frameFunc = buf.parseU32();
        int prolog = buf.parseU16();
        int saved = buf.parseU16();
        int flags = buf.parseU32();
        return new FrameData(
                FrameType.FRAME_DATA,
                new PdbInternalRva(codeStart),
                codeSize,
                locals,
                params,
                prolog,
                saved,
                maxStack,
                (flags & 1) != 0,
                (flags & 2) != 0,
                (flags & 4) != 0,
                false,
                new StringRef(frameFunc)
        );
    }

    private final class FrameDataIterator implements PdbIterator<FrameData> {

        private int oldIdx;
        private int newIdx;

        FrameDataIterator(int oldIdx, int newIdx) {
            this.oldIdx = oldIdx;
            this.newIdx = newIdx;
        }

        @Override
        public FrameData next() throws PdbException {
            boolean hasOld = oldIdx < oldCount;
            boolean hasNew = newIdx < newCount;
            if (!hasOld && !hasNew) return null;
            if (hasOld && hasNew) {
                int oldStart = oldCodeStart(oldIdx);
                int newStart = newCodeStart(newIdx);
                int cmp = Integer.compareUnsigned(newStart, oldStart);
                if (cmp < 0) {
                    return parseNew(newIdx++);
                } else if (cmp == 0) {
                    FrameData fd = parseNew(newIdx++);
                    oldIdx++;
                    return fd;
                } else {
                    return parseOld(oldIdx++);
                }
            }
            if (hasOld) {
                return parseOld(oldIdx++);
            }
            return parseNew(newIdx++);
        }
    }
}
