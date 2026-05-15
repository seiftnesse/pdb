package pl.seiftnesse.pdb;

import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.common.StreamIndex;
import pl.seiftnesse.pdb.dbi.DbiExtraStreams;
import pl.seiftnesse.pdb.dbi.DbiHeader;
import pl.seiftnesse.pdb.dbi.DebugInformation;
import pl.seiftnesse.pdb.dbi.Module;
import pl.seiftnesse.pdb.framedata.FrameTable;
import pl.seiftnesse.pdb.globals.GlobalSymbolIndex;
import pl.seiftnesse.pdb.globals.NameTable;
import pl.seiftnesse.pdb.globals.PublicSymbolIndex;
import pl.seiftnesse.pdb.modi.ModuleInfo;
import pl.seiftnesse.pdb.msf.Msf;
import pl.seiftnesse.pdb.msf.MsfFactory;
import pl.seiftnesse.pdb.msf.Stream;
import pl.seiftnesse.pdb.omap.AddressMap;
import pl.seiftnesse.pdb.omap.OmapTable;
import pl.seiftnesse.pdb.pdbi.PdbInformation;
import pl.seiftnesse.pdb.pdbi.StreamName;
import pl.seiftnesse.pdb.pe.ImageSectionHeader;
import pl.seiftnesse.pdb.source.Source;
import pl.seiftnesse.pdb.strings.StringTable;
import pl.seiftnesse.pdb.symbol.SymbolTable;
import pl.seiftnesse.pdb.tpi.IdInformation;
import pl.seiftnesse.pdb.tpi.TypeInformation;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class Pdb implements AutoCloseable {

    private static final int PDB_STREAM = 1;
    private static final int TPI_STREAM = 2;
    private static final int DBI_STREAM = 3;
    private static final int IPI_STREAM = 4;

    private final Source source;
    private final Msf msf;

    private DbiHeader dbiHeader;
    private DbiExtraStreams dbiExtraStreams;

    private Pdb(Source source, Msf msf) {
        this.source = source;
        this.msf = msf;
    }

    public static Pdb open(Source source) throws PdbException {
        Msf msf = MsfFactory.open(source);
        return new Pdb(source, msf);
    }

    public static Pdb open(Path path) throws PdbException, IOException {
        return open(new pl.seiftnesse.pdb.source.FileSource(path));
    }

    public PdbInformation pdbInformation() throws PdbException {
        return PdbInformation.parse(msf.get(PDB_STREAM));
    }

    public TypeInformation typeInformation() throws PdbException {
        return TypeInformation.parse(msf.get(TPI_STREAM));
    }

    public IdInformation idInformation() throws PdbException {
        return IdInformation.parse(msf.get(IPI_STREAM));
    }

    public DebugInformation debugInformation() throws PdbException {
        DebugInformation di = DebugInformation.parse(msf.get(DBI_STREAM));
        this.dbiHeader = di.header();
        return di;
    }

    private DbiHeader dbiHeader() throws PdbException {
        if (dbiHeader != null) return dbiHeader;
        Stream stream = msf.get(DBI_STREAM, 1024);
        ParseBuffer buf = stream.parseBuffer();
        DbiHeader h = DbiHeader.parse(buf);
        this.dbiHeader = h;
        return h;
    }

    public SymbolTable globalSymbols() throws PdbException {
        DbiHeader h = dbiHeader();
        Stream s = rawStream(h.symbolRecordsStream());
        if (s == null) {
            throw PdbException.globalSymbolsNotFound();
        }
        return new SymbolTable(s);
    }

    public GlobalSymbolIndex globalSymbolIndex() throws PdbException {
        DbiHeader h = dbiHeader();
        Stream s = rawStream(h.gsSymbolsStream());
        SymbolTable gss = globalSymbols();
        int numBuckets = pdbInformation().isMiniPdb()
                ? NameTable.MINI_PDB_NUM_BUCKETS
                : NameTable.DEFAULT_NUM_BUCKETS;
        if (s == null) {
            return new GlobalSymbolIndex(NameTable.empty(numBuckets), gss);
        }
        NameTable nt = NameTable.parse(s, numBuckets);
        return new GlobalSymbolIndex(nt, gss);
    }

    public PublicSymbolIndex publicSymbolIndex() throws PdbException {
        DbiHeader h = dbiHeader();
        Stream s = rawStream(h.psSymbolsStream());
        SymbolTable gss = globalSymbols();
        int numBuckets = pdbInformation().isMiniPdb()
                ? NameTable.MINI_PDB_NUM_BUCKETS
                : NameTable.DEFAULT_NUM_BUCKETS;
        if (s == null) {
            return PublicSymbolIndex.empty(gss, numBuckets);
        }
        return PublicSymbolIndex.parse(s, numBuckets, gss);
    }

    public ModuleInfo moduleInfo(Module module) throws PdbException {
        Stream s = rawStream(module.info().stream());
        if (s == null) return null;
        return ModuleInfo.parse(s, module);
    }

    private DbiExtraStreams extraStreams() throws PdbException {
        if (dbiExtraStreams != null) return dbiExtraStreams;
        DebugInformation di = debugInformation();
        DbiExtraStreams es = DbiExtraStreams.fromDebugInformation(di);
        this.dbiExtraStreams = es;
        return es;
    }

    public List<ImageSectionHeader> sections() throws PdbException {
        StreamIndex idx = extraStreams().sectionHeaders();
        Stream s = rawStream(idx);
        return parseSectionHeaders(s);
    }

    private List<ImageSectionHeader> originalSections() throws PdbException {
        StreamIndex idx = extraStreams().originalSectionHeaders();
        Stream s = rawStream(idx);
        return parseSectionHeaders(s);
    }

    private static List<ImageSectionHeader> parseSectionHeaders(Stream s) throws PdbException {
        if (s == null) return null;
        ParseBuffer buf = s.parseBuffer();
        List<ImageSectionHeader> headers = new ArrayList<>(buf.length() / 40);
        while (!buf.isEmpty()) {
            headers.add(ImageSectionHeader.parse(buf));
        }
        return headers;
    }

    public FrameTable frameTable() throws PdbException {
        DbiExtraStreams extra = extraStreams();
        Stream oldStream = rawStream(extra.fpo());
        Stream newStream = rawStream(extra.framedata());
        return FrameTable.parse(oldStream, newStream);
    }

    public AddressMap addressMap() throws PdbException {
        List<ImageSectionHeader> sections = sections();
        if (sections == null) sections = List.of();

        List<ImageSectionHeader> originalSections = originalSections();
        if (originalSections != null) {
            OmapTable fromSrc = omap(extraStreams().omapFromSrc());
            OmapTable toSrc = omap(extraStreams().omapToSrc());
            if (fromSrc == null || toSrc == null) {
                throw PdbException.addressMapNotFound();
            }
            return new AddressMap(originalSections, sections, fromSrc, toSrc);
        }
        return new AddressMap(sections, null, null, null);
    }

    private OmapTable omap(StreamIndex idx) throws PdbException {
        Stream s = rawStream(idx);
        return s == null ? null : OmapTable.parse(s);
    }

    public StringTable stringTable() throws PdbException {
        Stream s = namedStream("/names".getBytes());
        return StringTable.parse(s);
    }

    public Stream rawStream(StreamIndex index) throws PdbException {
        Integer num = index.msfNumber();
        return num == null ? null : msf.get(num);
    }

    public Stream namedStream(byte[] name) throws PdbException {
        PdbInformation info = pdbInformation();
        for (StreamName sn : info.streamNames()) {
            if (sn.name().bytesEqual(name)) {
                Stream s = rawStream(sn.streamId());
                if (s == null) throw PdbException.streamNameNotFound();
                return s;
            }
        }
        throw PdbException.streamNameNotFound();
    }

    @Override
    public void close() throws IOException {
        source.close();
    }
}
