package pl.seiftnesse.pdb.tpi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ItemIndex;
import pl.seiftnesse.pdb.common.ParseBuffer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

public final class ItemFinder<I extends ItemIndex, D> {

    private final ParseBuffer buffer;
    private final int minimumIndex;
    private final int maximumIndex;
    private final int headerSize;
    private final List<Integer> positions;
    private final int shift;
    private final IntFunction<I> indexCtor;
    private final ItemParser<I, D> parser;

    ItemFinder(ItemInformation<I, D> info, int shift) {
        this.buffer = info.stream().parseBuffer();
        this.minimumIndex = info.header().minimumIndex();
        this.maximumIndex = info.header().maximumIndex();
        this.headerSize = info.header().headerSize();
        this.indexCtor = info.indexCtor();
        this.parser = info.parser();
        this.shift = shift;

        int count = maximumIndex - minimumIndex;
        int roundBase = (1 << shift) - 1;
        int shiftedCount = ((count + roundBase) & ~roundBase) >> shift;
        this.positions = new ArrayList<>(shiftedCount);
        if (shiftedCount > 0) {
            positions.add(headerSize);
        }
    }

    private int[] resolve(int typeIndex) {
        int raw = typeIndex - minimumIndex;
        return new int[]{ raw >> shift, raw & ((1 << shift) - 1) };
    }

    public I maxIndex() {
        return indexCtor.apply(positions.isEmpty() ? 0 : (positions.size() << shift) + minimumIndex - 1);
    }

    public void update(ItemIter<I, D> iter) {
        int[] r = resolve(iter.currentIndex());
        if (r[1] == 0 && r[0] == positions.size()) {
            positions.add(iter.position());
        }
    }

    public Item<I, D> find(I index) throws PdbException {
        int raw = index.value();
        byte[] primitiveSentinel = {(byte) 0xFF, (byte) 0xFF};
        if (Integer.compareUnsigned(raw, minimumIndex) < 0) {
            return new Item<>(index, primitiveSentinel, 0, 2, parser);
        }
        if (Integer.compareUnsigned(raw, maximumIndex) > 0) {
            throw PdbException.typeNotFound(raw);
        }
        int[] r = resolve(raw);
        int vecIndex = r[0];
        int iterations = r[1];
        if (vecIndex >= positions.size()) {
            throw PdbException.typeNotIndexed(raw, maxIndex().value());
        }
        ParseBuffer buf = buffer.copy();
        buf.seek(positions.get(vecIndex));
        for (int i = 0; i < iterations; i++) {
            int len = buf.parseU16();
            buf.take(len);
        }
        int length = buf.parseU16();
        int offset = buf.takeOffset(length);
        return new Item<>(index, buf.backingData(), offset, length, parser);
    }
}
