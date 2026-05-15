package pl.seiftnesse.pdb.dbi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.StreamIndex;
import pl.seiftnesse.pdb.msf.Stream;

public record DbiHeader(
        int signature,
        HeaderVersion version,
        int age,
        StreamIndex gsSymbolsStream,
        int internalVersion,
        StreamIndex psSymbolsStream,
        int pdbDllBuildVersion,
        StreamIndex symbolRecordsStream,
        int pdbDllRbldVersion,
        int moduleListSize,
        int sectionContributionSize,
        int sectionMapSize,
        int fileInfoSize,
        int typeServerMapSize,
        int mfcTypeServerIndex,
        int debugHeaderSize,
        int ecSubstreamSize,
        int flags,
        int machineType,
        int reserved
) {

    public static DbiHeader parse(Stream stream) throws PdbException {
        return parse(stream.parseBuffer());
    }

    public static DbiHeader parse(ParseBuffer buf) throws PdbException {
        int signature = buf.parseU32();
        HeaderVersion version = HeaderVersion.fromRaw(buf.parseU32());
        int age = buf.parseU32();
        StreamIndex gs = new StreamIndex(buf.parseU16());
        int internalVersion = buf.parseU16();
        StreamIndex ps = new StreamIndex(buf.parseU16());
        int dllBuild = buf.parseU16();
        StreamIndex symRec = new StreamIndex(buf.parseU16());
        int dllRbld = buf.parseU16();
        int moduleListSize = buf.parseU32();
        int sectionContribSize = buf.parseU32();
        int sectionMapSize = buf.parseU32();
        int fileInfoSize = buf.parseU32();
        int typeServerMapSize = buf.parseU32();
        int mfcTypeServerIndex = buf.parseU32();
        int debugHeaderSize = buf.parseU32();
        int ecSubstreamSize = buf.parseU32();
        int flags = buf.parseU16();
        int machineType = buf.parseU16();
        int reserved = buf.parseU32();

        if (signature != 0xFFFF_FFFF) {
            throw PdbException.unimplemented("ancient DBI header");
        }
        return new DbiHeader(signature, version, age, gs, internalVersion, ps, dllBuild, symRec,
                dllRbld, moduleListSize, sectionContribSize, sectionMapSize, fileInfoSize,
                typeServerMapSize, mfcTypeServerIndex, debugHeaderSize, ecSubstreamSize,
                flags, machineType, reserved);
    }

    public static int headerSize() {
        return 64;
    }
}
