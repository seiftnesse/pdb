package pl.seiftnesse.pdb.dbi;

public sealed interface HeaderVersion {
    record V41() implements HeaderVersion {}
    record V50() implements HeaderVersion {}
    record V60() implements HeaderVersion {}
    record V70() implements HeaderVersion {}
    record V110() implements HeaderVersion {}
    record Other(int value) implements HeaderVersion {}

    static HeaderVersion fromRaw(int v) {
        return switch (v) {
            case 930803 -> new V41();
            case 19960307 -> new V50();
            case 19970606 -> new V60();
            case 19990903 -> new V70();
            case 20091201 -> new V110();
            default -> new Other(v);
        };
    }
}
