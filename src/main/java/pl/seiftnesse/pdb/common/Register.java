package pl.seiftnesse.pdb.common;

public record Register(int value) {

    public Register {
        value &= 0xFFFF;
    }
}
