package pl.seiftnesse.pdb.modi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.PdbIterator;

public final class InlineeIterator implements PdbIterator<Inlinee> {

    private final PdbIterator<InlineeSourceLine> source;

    InlineeIterator(PdbIterator<InlineeSourceLine> source) {
        this.source = source;
    }

    public static InlineeIterator empty() {
        return new InlineeIterator(() -> null);
    }

    public static InlineeIterator parse(byte[] data) throws PdbException {
        return parse(data, 0, data.length);
    }

    public static InlineeIterator parse(byte[] data, int offset, int length) throws PdbException {
        DebugSubsectionIterator iter = new DebugSubsectionIterator(data, offset, length);
        DebugSubsection sub;
        while ((sub = iter.next()) != null) {
            if (sub.kind() == DebugSubsectionKind.INLINEE_LINES) {
                DebugInlineeLinesSubsection s = DebugInlineeLinesSubsection.parse(
                        sub.data(), sub.offset(), sub.length());
                return new InlineeIterator(s.lines());
            }
        }
        return empty();
    }

    @Override
    public Inlinee next() throws PdbException {
        InlineeSourceLine line = source.next();
        return line == null ? null : new Inlinee(line);
    }
}
