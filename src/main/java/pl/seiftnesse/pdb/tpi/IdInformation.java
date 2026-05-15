package pl.seiftnesse.pdb.tpi;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.IdIndex;
import pl.seiftnesse.pdb.common.ParseBuffer;
import pl.seiftnesse.pdb.msf.Stream;

public final class IdInformation extends ItemInformation<IdIndex, IdData> {

    private IdInformation(Stream stream, TpiHeader header) {
        super(stream, header, IdIndex::new, (idx, buf) -> IdData.parse(buf));
    }

    public static IdInformation parse(Stream stream) throws PdbException {
        ParseBuffer buf = stream.parseBuffer();
        TpiHeader header = TpiHeader.parse(buf);
        return new IdInformation(stream, header);
    }
}
