package pl.seiftnesse.pdb;

import java.io.IOException;

public final class PdbException extends IOException {

    public enum Kind {
        UNRECOGNIZED_FILE_FORMAT,
        INVALID_PAGE_SIZE,
        PAGE_REFERENCE_OUT_OF_RANGE,
        STREAM_NOT_FOUND,
        STREAM_NAME_NOT_FOUND,
        INVALID_STREAM_LENGTH,
        IO,
        UNEXPECTED_EOF,
        UNIMPLEMENTED_FEATURE,
        GLOBAL_SYMBOLS_NOT_FOUND,
        SYMBOL_TOO_SHORT,
        UNIMPLEMENTED_SYMBOL_KIND,
        INVALID_TYPE_INFORMATION_HEADER,
        TYPE_TOO_SHORT,
        TYPE_NOT_FOUND,
        TYPE_NOT_INDEXED,
        UNIMPLEMENTED_TYPE_KIND,
        NOT_A_CROSS_MODULE_REF,
        CROSS_MODULE_REF_NOT_FOUND,
        UNEXPECTED_NUMERIC_PREFIX,
        ADDRESS_MAP_NOT_FOUND,
        UNIMPLEMENTED_DEBUG_SUBSECTION,
        UNIMPLEMENTED_FILE_CHECKSUM_KIND,
        INVALID_FILE_CHECKSUM_OFFSET,
        LINES_NOT_FOUND,
        INVALID_COMPRESSED_ANNOTATION,
        UNKNOWN_BINARY_ANNOTATION
    }

    private final Kind kind;
    private final long numericPayload;

    private PdbException(Kind kind, String message, long numericPayload, Throwable cause) {
        super(message, cause);
        this.kind = kind;
        this.numericPayload = numericPayload;
    }

    public Kind kind() {
        return kind;
    }

    public long numericPayload() {
        return numericPayload;
    }

    public static PdbException of(Kind kind, String message) {
        return new PdbException(kind, message, 0, null);
    }

    public static PdbException of(Kind kind, String message, long payload) {
        return new PdbException(kind, message, payload, null);
    }

    public static PdbException io(IOException cause) {
        return new PdbException(Kind.IO, "IO error while reading PDB: " + cause.getMessage(), 0, cause);
    }

    public static PdbException eof() {
        return new PdbException(Kind.UNEXPECTED_EOF, "Unexpected end of input", 0, null);
    }

    public static PdbException unimplemented(String feature) {
        return new PdbException(Kind.UNIMPLEMENTED_FEATURE, "Unimplemented PDB feature: " + feature, 0, null);
    }

    public static PdbException streamNotFound(int streamNumber) {
        return new PdbException(Kind.STREAM_NOT_FOUND,
                "The requested stream (" + streamNumber + ") is not stored in this file", streamNumber, null);
    }

    public static PdbException pageOutOfRange(int page) {
        return new PdbException(Kind.PAGE_REFERENCE_OUT_OF_RANGE,
                "MSF referred to page number (" + page + ") out of range", page, null);
    }

    public static PdbException invalidPageSize(int size) {
        return new PdbException(Kind.INVALID_PAGE_SIZE,
                "The MSF header specifies an invalid page size (" + size + " bytes)", size, null);
    }

    public static PdbException invalidStreamLength(String streamName) {
        return new PdbException(Kind.INVALID_STREAM_LENGTH,
                streamName + " stream has an invalid length or alignment for its records", 0, null);
    }

    public static PdbException invalidTypeHeader(String reason) {
        return new PdbException(Kind.INVALID_TYPE_INFORMATION_HEADER,
                "The type information header was invalid: " + reason, 0, null);
    }

    public static PdbException typeNotFound(int index) {
        return new PdbException(Kind.TYPE_NOT_FOUND, "Type " + index + " not found", index, null);
    }

    public static PdbException typeNotIndexed(int index, int indexedCount) {
        return new PdbException(Kind.TYPE_NOT_INDEXED,
                "Type " + index + " not indexed (index covers " + indexedCount + ")", index, null);
    }

    public static PdbException unimplementedTypeKind(int kind) {
        return new PdbException(Kind.UNIMPLEMENTED_TYPE_KIND,
                String.format("Support for types of kind 0x%04x is not implemented", kind), kind, null);
    }

    public static PdbException unimplementedSymbolKind(int kind) {
        return new PdbException(Kind.UNIMPLEMENTED_SYMBOL_KIND,
                String.format("Support for symbols of kind 0x%04x is not implemented", kind), kind, null);
    }

    public static PdbException unexpectedNumericPrefix(int prefix) {
        return new PdbException(Kind.UNEXPECTED_NUMERIC_PREFIX,
                String.format("Variable-length numeric parsing encountered an unexpected prefix (0x%04x)", prefix),
                prefix, null);
    }

    public static PdbException unimplementedDebugSubsection(int kind) {
        return new PdbException(Kind.UNIMPLEMENTED_DEBUG_SUBSECTION,
                String.format("Debug module subsection of kind 0x%04x is not implemented", kind), kind, null);
    }

    public static PdbException unimplementedFileChecksumKind(int kind) {
        return new PdbException(Kind.UNIMPLEMENTED_FILE_CHECKSUM_KIND,
                "Unknown source file checksum kind " + kind, kind, null);
    }

    public static PdbException invalidFileChecksumOffset(int offset) {
        return new PdbException(Kind.INVALID_FILE_CHECKSUM_OFFSET,
                String.format("Invalid source file checksum offset 0x%x", offset), offset, null);
    }

    public static PdbException invalidCompressedAnnotation() {
        return new PdbException(Kind.INVALID_COMPRESSED_ANNOTATION,
                "A binary annotation was compressed incorrectly", 0, null);
    }

    public static PdbException unknownBinaryAnnotation(int value) {
        return new PdbException(Kind.UNKNOWN_BINARY_ANNOTATION,
                "Unknown binary annotation " + value, value, null);
    }

    public static PdbException notCrossModule(int index) {
        return new PdbException(Kind.NOT_A_CROSS_MODULE_REF,
                String.format("Type 0x%06x is not a cross module reference", index), index, null);
    }

    public static PdbException crossModuleRefNotFound(int index) {
        return new PdbException(Kind.CROSS_MODULE_REF_NOT_FOUND,
                String.format("Cross module reference 0x%06x not found in imports", index), index, null);
    }

    public static PdbException addressMapNotFound() {
        return new PdbException(Kind.ADDRESS_MAP_NOT_FOUND,
                "Required mapping for virtual addresses (OMAP) was not found", 0, null);
    }

    public static PdbException linesNotFound() {
        return new PdbException(Kind.LINES_NOT_FOUND, "The lines table is missing", 0, null);
    }

    public static PdbException globalSymbolsNotFound() {
        return new PdbException(Kind.GLOBAL_SYMBOLS_NOT_FOUND,
                "The global shared symbol table is missing", 0, null);
    }

    public static PdbException symbolTooShort() {
        return new PdbException(Kind.SYMBOL_TOO_SHORT,
                "A symbol record's length value was impossibly small", 0, null);
    }

    public static PdbException typeTooShort() {
        return new PdbException(Kind.TYPE_TOO_SHORT,
                "A type record's length value was impossibly small", 0, null);
    }

    public static PdbException streamNameNotFound() {
        return new PdbException(Kind.STREAM_NAME_NOT_FOUND,
                "A stream requested by name was not found", 0, null);
    }
}
