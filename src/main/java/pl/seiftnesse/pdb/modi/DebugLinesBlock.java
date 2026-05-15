package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.common.ParseBuffer;

final class DebugLinesBlock {

    final DebugLinesBlockHeader header;
    private final byte[] data;
    private final int lineDataOffset;
    private final int lineDataLength;
    private final int columnDataOffset;
    private final int columnDataLength;

    DebugLinesBlock(DebugLinesBlockHeader header, byte[] data,
                    int lineDataOffset, int lineDataLength,
                    int columnDataOffset, int columnDataLength) {
        this.header = header;
        this.data = data;
        this.lineDataOffset = lineDataOffset;
        this.lineDataLength = lineDataLength;
        this.columnDataOffset = columnDataOffset;
        this.columnDataLength = columnDataLength;
    }

    DebugLinesIterator lines() {
        return new DebugLinesIterator(header, new ParseBuffer(data, lineDataOffset, lineDataLength));
    }

    DebugColumnsIterator columns() {
        return new DebugColumnsIterator(new ParseBuffer(data, columnDataOffset, columnDataLength));
    }
}
