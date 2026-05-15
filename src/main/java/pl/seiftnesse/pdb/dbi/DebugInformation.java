package pl.seiftnesse.pdb.dbi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.msf.Stream;

public final class DebugInformation {

    private final Stream stream;
    private final DbiHeader header;
    private final int headerLen;

    private DebugInformation(Stream stream, DbiHeader header, int headerLen) {
        this.stream = stream;
        this.header = header;
        this.headerLen = headerLen;
    }

    public static DebugInformation parse(Stream stream) throws PdbException {
        ParseBuffer buf = stream.parseBuffer();
        DbiHeader header = DbiHeader.parse(buf);
        int headerLen = buf.position();
        return new DebugInformation(stream, header, headerLen);
    }

    public DbiHeader header() {
        return header;
    }

    int headerLen() {
        return headerLen;
    }

    ParseBuffer streamBuffer() {
        return stream.parseBuffer();
    }

    public MachineType machineType() {
        return MachineType.fromRaw(header.machineType());
    }

    public Integer age() {
        return header.age() == 0 ? null : header.age();
    }

    public ModuleIter modules() throws PdbException {
        ParseBuffer buf = stream.parseBuffer();
        buf.take(headerLen);
        ParseBuffer modules = buf.subView(header.moduleListSize());
        return new ModuleIter(modules);
    }

    public DbiSectionContributionIter sectionContributions() throws PdbException {
        ParseBuffer buf = stream.parseBuffer();
        buf.take(headerLen + header.moduleListSize());
        ParseBuffer contributions = buf.subView(header.sectionContributionSize());
        return DbiSectionContributionIter.parse(contributions);
    }
}
