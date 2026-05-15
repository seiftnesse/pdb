package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.PdbIterator;

public final class FileIterator implements PdbIterator<FileInfo> {

    private final PdbIterator<DebugFileChecksumsSubsection.FileChecksumEntry> entries;

    FileIterator(PdbIterator<DebugFileChecksumsSubsection.FileChecksumEntry> entries) {
        this.entries = entries;
    }

    public static FileIterator empty() {
        return new FileIterator(() -> null);
    }

    @Override
    public FileInfo next() throws PdbException {
        DebugFileChecksumsSubsection.FileChecksumEntry entry = entries.next();
        return entry == null ? null : new FileInfo(entry.name(), entry.checksum());
    }
}
