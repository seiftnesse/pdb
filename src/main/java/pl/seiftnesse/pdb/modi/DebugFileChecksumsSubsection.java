package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.PdbIterator;
import pl.seiftnesse.pdb.common.FileIndex;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.StringRef;

final class DebugFileChecksumsSubsection {

    private final byte[] data;
    private final int offset;
    private final int length;

    static final DebugFileChecksumsSubsection EMPTY = new DebugFileChecksumsSubsection(new byte[0], 0, 0);

    DebugFileChecksumsSubsection(byte[] data, int offset, int length) {
        this.data = data;
        this.offset = offset;
        this.length = length;
    }

    PdbIterator<FileChecksumEntry> entries() throws PdbException {
        return entriesAtOffset(new FileIndex(0));
    }

    PdbIterator<FileChecksumEntry> entriesAtOffset(FileIndex fileOffset) throws PdbException {
        ParseBuffer buf = new ParseBuffer(data, offset, length);
        buf.take(fileOffset.value());
        return new Iter(buf);
    }

    record FileChecksumEntry(StringRef name, FileChecksum checksum) {}

    private static final class Iter implements PdbIterator<FileChecksumEntry> {

        private final ParseBuffer buf;

        Iter(ParseBuffer buf) {
            this.buf = buf;
        }

        @Override
        public FileChecksumEntry next() throws PdbException {
            if (buf.isEmpty()) return null;
            int nameOffset = buf.parseU32();
            int checksumSize = buf.parseU8();
            int kind = buf.parseU8();
            byte[] checksumData = buf.take(checksumSize);
            FileChecksum checksum = switch (kind) {
                case 0 -> new FileChecksum.None();
                case 1 -> new FileChecksum.Md5(checksumData);
                case 2 -> new FileChecksum.Sha1(checksumData);
                case 3 -> new FileChecksum.Sha256(checksumData);
                default -> throw PdbException.unimplementedFileChecksumKind(kind);
            };
            buf.align(4);
            return new FileChecksumEntry(new StringRef(nameOffset), checksum);
        }
    }
}
