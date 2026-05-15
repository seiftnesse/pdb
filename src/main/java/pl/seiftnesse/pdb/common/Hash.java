package pl.seiftnesse.pdb.common;

public final class Hash {

    private Hash() {}

    public static int hashU32(byte[] data, int offset, int length) {
        int h = 0;
        int pos = offset;
        int end = offset + length;

        while (end - pos >= 4) {
            int u = (data[pos] & 0xFF)
                    | ((data[pos + 1] & 0xFF) << 8)
                    | ((data[pos + 2] & 0xFF) << 16)
                    | ((data[pos + 3] & 0xFF) << 24);
            h ^= u;
            pos += 4;
        }

        if (end - pos >= 2) {
            int u16 = (data[pos] & 0xFF) | ((data[pos + 1] & 0xFF) << 8);
            h ^= u16;
            pos += 2;
        }

        if (pos < end) {
            h ^= data[pos] & 0xFF;
        }

        h |= 0x20202020;
        h ^= h >>> 11;
        return h ^ (h >>> 16);
    }

    public static int hashModU32(byte[] data, int offset, int length, int m) {
        return Integer.remainderUnsigned(hashU32(data, offset, length), m);
    }

    public static int hashModU32(RawString s, int m) {
        return hashModU32(s.backingData(), s.offset(), s.length(), m);
    }
}
