package pl.seiftnesse.pdb.common;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;

public final class RawString {

    private static final RawString EMPTY = new RawString(new byte[0], 0, 0);

    private final byte[] data;
    private final int offset;
    private final int length;

    public RawString(byte[] data, int offset, int length) {
        this.data = data;
        this.offset = offset;
        this.length = length;
    }

    public static RawString empty() {
        return EMPTY;
    }

    public static RawString of(byte[] bytes) {
        return new RawString(bytes, 0, bytes.length);
    }

    public static RawString of(String s) {
        byte[] bytes = s.getBytes(StandardCharsets.UTF_8);
        return new RawString(bytes, 0, bytes.length);
    }

    public byte[] asBytes() {
        if (offset == 0 && length == data.length) {
            return data;
        }
        return Arrays.copyOfRange(data, offset, offset + length);
    }

    public byte[] backingData() {
        return data;
    }

    public int offset() {
        return offset;
    }

    public boolean equalsIgnoreAsciiCase(byte[] other) {
        if (other.length != length) return false;
        for (int i = 0; i < length; i++) {
            int a = data[offset + i] & 0xFF;
            int b = other[i] & 0xFF;
            if (a >= 'A' && a <= 'Z') a += 32;
            if (b >= 'A' && b <= 'Z') b += 32;
            if (a != b) return false;
        }
        return true;
    }

    public int length() {
        return length;
    }

    public boolean isEmpty() {
        return length == 0;
    }

    public String toStringLossy() {
        return new String(data, offset, length, StandardCharsets.UTF_8);
    }

    @Override
    public String toString() {
        return toStringLossy();
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof RawString other)) return false;
        if (length != other.length) return false;
        for (int i = 0; i < length; i++) {
            if (data[offset + i] != other.data[other.offset + i]) return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        int h = 1;
        for (int i = 0; i < length; i++) {
            h = 31 * h + data[offset + i];
        }
        return h;
    }

    public boolean bytesEqual(byte[] other) {
        if (other.length != length) return false;
        for (int i = 0; i < length; i++) {
            if (data[offset + i] != other[i]) return false;
        }
        return true;
    }
}
