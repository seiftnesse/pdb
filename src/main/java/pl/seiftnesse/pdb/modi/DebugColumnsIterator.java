package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.PdbIterator;
import pl.seiftnesse.pdb.common.ParseBuffer;

final class DebugColumnsIterator implements PdbIterator<DebugColumnsIterator.Entry> {

    private final ParseBuffer buf;

    static final DebugColumnsIterator EMPTY = new DebugColumnsIterator(new ParseBuffer(new byte[0]));

    DebugColumnsIterator(ParseBuffer buf) {
        this.buf = buf;
    }

    record Entry(int startColumn, int endColumn) {}

    @Override
    public Entry next() throws PdbException {
        if (buf.isEmpty()) return null;
        return new Entry(buf.parseU16(), buf.parseU16());
    }
}
