package pl.seiftnesse.pdb.msf;

import pl.seiftnesse.pdb.source.SourceSlice;

import java.util.ArrayList;
import java.util.List;

public final class PageList {

    private final int pageSize;
    private final List<SourceSlice> slices = new ArrayList<>();
    private Integer lastPage = null;
    private boolean truncated = false;

    public PageList(int pageSize) {
        this.pageSize = pageSize;
    }

    public void push(int page) {
        if (truncated) {
            throw new IllegalStateException("Cannot push after truncate");
        }
        boolean continuous = lastPage != null && lastPage + 1 == page;
        if (continuous && !slices.isEmpty()) {
            SourceSlice last = slices.removeLast();
            slices.add(new SourceSlice(last.offset(), last.size() + pageSize));
        } else {
            slices.add(new SourceSlice((long) pageSize * (page & 0xFFFF_FFFFL), pageSize));
        }
        lastPage = page;
    }

    public void truncate(int bytes) {
        List<SourceSlice> next = new ArrayList<>();
        int remaining = bytes;
        for (SourceSlice slice : slices) {
            if (remaining <= 0) break;
            int size = Math.min(slice.size(), remaining);
            next.add(new SourceSlice(slice.offset(), size));
            remaining -= size;
        }
        slices.clear();
        slices.addAll(next);
        truncated = true;
    }

    public int totalBytes() {
        int sum = 0;
        for (SourceSlice s : slices) {
            sum += s.size();
        }
        return sum;
    }

    public SourceSlice[] sourceSlices() {
        return slices.toArray(new SourceSlice[0]);
    }
}
