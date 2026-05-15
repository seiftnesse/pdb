package pl.seiftnesse.pdb.dbi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.PdbIterator;
import pl.seiftnesse.pdb.common.ParseBuffer;

public final class DbiSectionContributionIter implements PdbIterator<DbiSectionContribution> {

    private static final int V60 = 0xEFFE_0000 + 19_970_605;
    private static final int V2 = 0xEFFE_0000 + 20_140_516;

    private final ParseBuffer buf;
    private final int version;

    private DbiSectionContributionIter(ParseBuffer buf, int version) {
        this.buf = buf;
        this.version = version;
    }

    public static DbiSectionContributionIter parse(ParseBuffer buf) throws PdbException {
        int version = buf.parseU32();
        return new DbiSectionContributionIter(buf, version);
    }

    @Override
    public DbiSectionContribution next() throws PdbException {
        if (buf.isEmpty()) return null;
        DbiSectionContribution c = DbiSectionContribution.parse(buf);
        if (version == V2) {
            buf.parseU32();
        }
        return c;
    }
}
