package pl.seiftnesse.pdb.common;

import pl.seiftnesse.pdb.PdbException;

public final class ParseBuffer {

    private final byte[] data;
    private final int base;
    private int end;
    private int pos;

    public ParseBuffer(byte[] data) {
        this(data, 0, data.length);
    }

    public ParseBuffer(byte[] data, int offset, int length) {
        this.data = data;
        this.base = offset;
        this.end = offset + length;
        this.pos = offset;
    }

    public ParseBuffer copy() {
        ParseBuffer b = new ParseBuffer(data, base, end - base);
        b.pos = this.pos;
        return b;
    }

    public int length() {
        return end - pos;
    }

    public boolean isEmpty() {
        return pos >= end;
    }

    public int position() {
        return pos - base;
    }

    public void seek(int absolutePos) {
        int target = base + absolutePos;
        if (target > end) target = end;
        if (target < base) target = base;
        this.pos = target;
    }

    public void truncate(int newLength) throws PdbException {
        if (end - base < newLength) {
            throw PdbException.eof();
        }
        this.end = base + newLength;
        if (this.pos > end) this.pos = end;
    }

    public void align(int alignment) throws PdbException {
        int relPos = pos - base;
        int diff = relPos % alignment;
        if (diff > 0) {
            int skip = alignment - diff;
            if (length() < skip) {
                throw PdbException.eof();
            }
            pos += skip;
        }
    }

    public int parseU8() throws PdbException {
        if (pos >= end) throw PdbException.eof();
        return data[pos++] & 0xFF;
    }

    public int peekU8() throws PdbException {
        if (pos >= end) throw PdbException.eof();
        return data[pos] & 0xFF;
    }

    public int parseI8() throws PdbException {
        if (pos >= end) throw PdbException.eof();
        return (int) data[pos++];
    }

    public int parseU16() throws PdbException {
        if (pos + 2 > end) throw PdbException.eof();
        int v = (data[pos] & 0xFF) | ((data[pos + 1] & 0xFF) << 8);
        pos += 2;
        return v;
    }

    public int peekU16() throws PdbException {
        if (pos + 2 > end) throw PdbException.eof();
        return (data[pos] & 0xFF) | ((data[pos + 1] & 0xFF) << 8);
    }

    public short parseI16() throws PdbException {
        return (short) parseU16();
    }

    public int parseU32() throws PdbException {
        if (pos + 4 > end) throw PdbException.eof();
        int v = (data[pos] & 0xFF)
                | ((data[pos + 1] & 0xFF) << 8)
                | ((data[pos + 2] & 0xFF) << 16)
                | ((data[pos + 3] & 0xFF) << 24);
        pos += 4;
        return v;
    }

    public int parseI32() throws PdbException {
        return parseU32();
    }

    public long parseU32AsLong() throws PdbException {
        return parseU32() & 0xFFFF_FFFFL;
    }

    public long parseU64() throws PdbException {
        if (pos + 8 > end) throw PdbException.eof();
        long lo = parseU32() & 0xFFFF_FFFFL;
        long hi = parseU32() & 0xFFFF_FFFFL;
        return (hi << 32) | lo;
    }

    public long parseI64() throws PdbException {
        return parseU64();
    }

    public byte[] take(int n) throws PdbException {
        if (length() < n) throw PdbException.eof();
        byte[] copy = new byte[n];
        System.arraycopy(data, pos, copy, 0, n);
        pos += n;
        return copy;
    }

    public int takeOffset(int n) throws PdbException {
        if (length() < n) throw PdbException.eof();
        int o = pos;
        pos += n;
        return o;
    }

    public byte[] backingData() {
        return data;
    }

    public RawString parseCString() throws PdbException {
        int start = pos;
        while (pos < end) {
            if (data[pos] == 0) {
                int len = pos - start;
                pos++;
                return new RawString(data, start, len);
            }
            pos++;
        }
        throw PdbException.eof();
    }

    public RawString parseU8PascalString() throws PdbException {
        int len = parseU8();
        if (length() < len) throw PdbException.eof();
        RawString s = new RawString(data, pos, len);
        pos += len;
        return s;
    }

    public RawString takeRawString(int n) throws PdbException {
        if (length() < n) throw PdbException.eof();
        RawString s = new RawString(data, pos, n);
        pos += n;
        return s;
    }

    public ParseBuffer subView(int len) throws PdbException {
        if (length() < len) throw PdbException.eof();
        ParseBuffer sub = new ParseBuffer(data, pos, len);
        pos += len;
        return sub;
    }
}
