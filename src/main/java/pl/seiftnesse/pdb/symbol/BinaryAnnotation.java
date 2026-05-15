package pl.seiftnesse.pdb.symbol;

import pl.seiftnesse.pdb.common.FileIndex;

public sealed interface BinaryAnnotation {

    record CodeOffset(int value) implements BinaryAnnotation {}
    record ChangeCodeOffsetBase(int value) implements BinaryAnnotation {}
    record ChangeCodeOffset(int value) implements BinaryAnnotation {}
    record ChangeCodeLength(int value) implements BinaryAnnotation {}
    record ChangeFile(FileIndex value) implements BinaryAnnotation {}
    record ChangeLineOffset(int value) implements BinaryAnnotation {}
    record ChangeLineEndDelta(int value) implements BinaryAnnotation {}
    record ChangeRangeKind(int value) implements BinaryAnnotation {}
    record ChangeColumnStart(int value) implements BinaryAnnotation {}
    record ChangeColumnEndDelta(int value) implements BinaryAnnotation {}
    record ChangeCodeOffsetAndLineOffset(int codeOffset, int lineOffset) implements BinaryAnnotation {}
    record ChangeCodeLengthAndCodeOffset(int codeLength, int codeOffset) implements BinaryAnnotation {}
    record ChangeColumnEnd(int value) implements BinaryAnnotation {}

    default boolean emitsLineInfo() {
        return this instanceof ChangeCodeOffset
                || this instanceof ChangeCodeOffsetAndLineOffset
                || this instanceof ChangeCodeLengthAndCodeOffset;
    }
}
