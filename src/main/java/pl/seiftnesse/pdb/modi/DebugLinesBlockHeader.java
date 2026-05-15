package pl.seiftnesse.pdb.modi;

record DebugLinesBlockHeader(int fileIndex, int numLines, int blockSize) {

    static final int SIZE = 12;
    static final int LINE_ENTRY_SIZE = 8;
    static final int COLUMN_ENTRY_SIZE = 4;

    int dataSize() {
        return blockSize - SIZE;
    }

    int lineSize() {
        return numLines * LINE_ENTRY_SIZE;
    }

    int columnSize(DebugLinesHeader subsection) {
        if (subsection.hasColumns()) {
            return numLines * COLUMN_ENTRY_SIZE;
        }
        return 0;
    }
}
