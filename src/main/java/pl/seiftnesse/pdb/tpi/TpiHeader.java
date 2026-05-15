package pl.seiftnesse.pdb.tpi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ParseBuffer;

public record TpiHeader(
        int version,
        int headerSize,
        int minimumIndex,
        int maximumIndex,
        int gprecSize,
        int tpiHashStream,
        int tpiHashPadStream,
        int hashKeySize,
        int hashBucketSize
) {

    public static TpiHeader empty() {
        return new TpiHeader(0, 0, 0, 0, 0, 0, 0, 0, 0);
    }

    public static TpiHeader parse(ParseBuffer buf) throws PdbException {
        if (buf.isEmpty()) {
            return empty();
        }
        int version = buf.parseU32();
        int headerSize = buf.parseU32();
        int min = buf.parseU32();
        int max = buf.parseU32();
        int gprec = buf.parseU32();
        int hashStream = buf.parseU16();
        int hashPadStream = buf.parseU16();
        int hashKey = buf.parseU32();
        int hashBucket = buf.parseU32();
        buf.parseI32(); buf.parseU32();
        buf.parseI32(); buf.parseU32();
        buf.parseI32(); buf.parseU32();

        int bytesRead = buf.position();
        if (headerSize < bytesRead) {
            throw PdbException.invalidTypeHeader("header size is impossibly small");
        }
        if (headerSize > 1024) {
            throw PdbException.invalidTypeHeader("header size is unreasonably large");
        }
        buf.take(headerSize - bytesRead);

        if (Integer.compareUnsigned(min, 4096) < 0) {
            throw PdbException.invalidTypeHeader("minimum type index is < 4096");
        }
        if (Integer.compareUnsigned(max, min) < 0) {
            throw PdbException.invalidTypeHeader("maximum type index is < minimum type index");
        }
        return new TpiHeader(version, headerSize, min, max, gprec, hashStream, hashPadStream,
                hashKey, hashBucket);
    }
}
