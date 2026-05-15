package pl.seiftnesse.pdb.tpi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ItemIndex;
import pl.seiftnesse.pdb.common.ParseBuffer;

public final class Item<I extends ItemIndex, D> {

    private final I index;
    private final byte[] backing;
    private final int offset;
    private final int length;
    private final ItemParser<I, D> parser;

    Item(I index, byte[] backing, int offset, int length, ItemParser<I, D> parser) {
        this.index = index;
        this.backing = backing;
        this.offset = offset;
        this.length = length;
        this.parser = parser;
    }

    public I index() {
        return index;
    }

    public int length() {
        return length;
    }

    public boolean isEmpty() {
        return length == 0;
    }

    public int rawKind() {
        if (length < 2) return 0;
        return (backing[offset] & 0xFF) | ((backing[offset + 1] & 0xFF) << 8);
    }

    public D parse() throws PdbException {
        return parser.parse(index, new ParseBuffer(backing, offset, length));
    }
}
