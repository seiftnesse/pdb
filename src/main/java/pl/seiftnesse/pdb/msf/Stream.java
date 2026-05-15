package pl.seiftnesse.pdb.msf;

import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.source.SourceView;

public final class Stream {

    private final SourceView view;

    public Stream(SourceView view) {
        this.view = view;
    }

    public ParseBuffer parseBuffer() {
        return new ParseBuffer(view.asBytes());
    }

    public byte[] asBytes() {
        return view.asBytes();
    }

    public int length() {
        return view.length();
    }
}
