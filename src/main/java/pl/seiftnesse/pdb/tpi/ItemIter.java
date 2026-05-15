package pl.seiftnesse.pdb.tpi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.PdbIterator;
import pl.seiftnesse.pdb.common.ItemIndex;
import pl.seiftnesse.pdb.common.ParseBuffer;

import java.util.function.IntFunction;

public final class ItemIter<I extends ItemIndex, D> implements PdbIterator<Item<I, D>> {

    private final ParseBuffer buf;
    private int index;
    private final IntFunction<I> indexCtor;
    private final ItemParser<I, D> parser;

    ItemIter(ParseBuffer buf, int startIndex, IntFunction<I> indexCtor, ItemParser<I, D> parser) {
        this.buf = buf;
        this.index = startIndex;
        this.indexCtor = indexCtor;
        this.parser = parser;
    }

    int position() {
        return buf.position();
    }

    int currentIndex() {
        return index;
    }

    @Override
    public Item<I, D> next() throws PdbException {
        if (buf.isEmpty()) return null;
        int length = buf.parseU16();
        if (length < 2) {
            throw PdbException.typeTooShort();
        }
        int offset = buf.takeOffset(length);
        I i = indexCtor.apply(index);
        index++;
        return new Item<>(i, buf.backingData(), offset, length, parser);
    }
}
