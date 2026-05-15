package pl.seiftnesse.pdb.modi;

public record DebugSubsection(DebugSubsectionKind kind, byte[] data, int offset, int length) {
}
