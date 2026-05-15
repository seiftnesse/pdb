package pl.seiftnesse.pdb.modi;

public sealed interface FileChecksum {
    record None() implements FileChecksum {}
    record Md5(byte[] bytes) implements FileChecksum {}
    record Sha1(byte[] bytes) implements FileChecksum {}
    record Sha256(byte[] bytes) implements FileChecksum {}
}
