package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.PdbIterator;
import pl.seiftnesse.pdb.common.ParseBuffer;

final class DebugLinesIterator implements PdbIterator<LineEntry> {

    final DebugLinesBlockHeader block;
    private final ParseBuffer buf;

    static final DebugLinesIterator EMPTY = new DebugLinesIterator(null, new ParseBuffer(new byte[0]));

    DebugLinesIterator(DebugLinesBlockHeader block, ParseBuffer buf) {
        this.block = block;
        this.buf = buf;
    }

    @Override
    public LineEntry next() throws PdbException {
        if (buf.isEmpty()) return null;
        int offset = buf.parseU32();
        int flags = buf.parseU32();
        return LineEntry.parse(offset, flags);
    }
}
