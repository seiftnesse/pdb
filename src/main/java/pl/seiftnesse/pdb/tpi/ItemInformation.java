package pl.seiftnesse.pdb.tpi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ItemIndex;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.msf.Stream;

import java.util.function.IntFunction;

public abstract class ItemInformation<I extends ItemIndex, D> {

    private final Stream stream;
    private final TpiHeader header;
    private final IntFunction<I> indexCtor;
    private final ItemParser<I, D> parser;

    protected ItemInformation(Stream stream, TpiHeader header, IntFunction<I> indexCtor, ItemParser<I, D> parser) {
        this.stream = stream;
        this.header = header;
        this.indexCtor = indexCtor;
        this.parser = parser;
    }

    public TpiHeader header() {
        return header;
    }

    public Stream stream() {
        return stream;
    }

    public ItemParser<I, D> parser() {
        return parser;
    }

    public IntFunction<I> indexCtor() {
        return indexCtor;
    }

    public ItemIter<I, D> iter() {
        ParseBuffer buf = stream.parseBuffer();
        try {
            buf.take(header.headerSize());
        } catch (PdbException e) {
            throw new IllegalStateException(e);
        }
        return new ItemIter<>(buf, header.minimumIndex(), indexCtor, parser);
    }

    public int len() {
        return header.maximumIndex() - header.minimumIndex();
    }

    public boolean isEmpty() {
        return len() == 0;
    }

    public ItemFinder<I, D> finder() {
        return new ItemFinder<>(this, 3);
    }
}
