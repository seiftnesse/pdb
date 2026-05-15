package pl.seiftnesse.pdb.modi;

sealed interface LineEntry {

    record Number(int offset, int startLine, int endLine, LineInfoKind kind) implements LineEntry {}

    record Marker(int offset, MarkerKind kind) implements LineEntry {}

    enum MarkerKind { DO_NOT_STEP_ONTO, DO_NOT_STEP_INTO }

    static LineEntry parse(int offset, int flags) {
        int startLine = flags & 0x00FF_FFFF;
        MarkerKind marker = switch (startLine) {
            case 0xfeefee -> MarkerKind.DO_NOT_STEP_ONTO;
            case 0xf00f00 -> MarkerKind.DO_NOT_STEP_INTO;
            default -> null;
        };
        if (marker != null) {
            return new Marker(offset, marker);
        }
        int lineDelta = flags & 0x7F;
        int highStart = startLine & ~0x7F;
        int endLine = highStart | lineDelta;
        if (endLine < startLine) endLine += 1 << 7;
        LineInfoKind kind = (flags & 0x8000_0000) != 0 ? LineInfoKind.STATEMENT : LineInfoKind.EXPRESSION;
        return new Number(offset, startLine, endLine, kind);
    }
}
