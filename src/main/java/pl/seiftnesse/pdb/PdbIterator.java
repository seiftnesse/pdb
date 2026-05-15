package pl.seiftnesse.pdb;

import java.util.ArrayList;
import java.util.List;

@FunctionalInterface
public interface PdbIterator<T> {

    T next() throws PdbException;

    default List<T> toList() throws PdbException {
        List<T> out = new ArrayList<>();
        T item;
        while ((item = next()) != null) {
            out.add(item);
        }
        return out;
    }

    default long count() throws PdbException {
        long c = 0;
        while (next() != null) {
            c++;
        }
        return c;
    }
}
