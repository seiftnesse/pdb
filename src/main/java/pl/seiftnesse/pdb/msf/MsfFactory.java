package pl.seiftnesse.pdb.msf;

import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.source.Source;
import pl.seiftnesse.pdb.source.SourceSlice;
import pl.seiftnesse.pdb.source.SourceView;

import java.io.EOFException;
import java.io.IOException;

public final class MsfFactory {

    private static final byte[] SMALL_MAGIC = {
            'M', 'i', 'c', 'r', 'o', 's', 'o', 'f', 't', ' ', 'C', '/', 'C', '+', '+', ' ',
            'p', 'r', 'o', 'g', 'r', 'a', 'm', ' ', 'd', 'a', 't', 'a', 'b', 'a', 's', 'e', ' ',
            '2', '.', '0', '0', '\r', '\n', 0x1a, 'J', 'G'
    };

    private MsfFactory() {}

    public static Msf open(Source source) throws PdbException {
        PageList header = new PageList(4096);
        header.push(0);
        SourceView headerView;
        try {
            headerView = source.view(header.sourceSlices());
        } catch (EOFException eof) {
            throw PdbException.of(PdbException.Kind.UNRECOGNIZED_FILE_FORMAT, "File too small");
        } catch (IOException e) {
            throw PdbException.io(e);
        }
        byte[] bytes = headerView.asBytes();
        if (headerMatches(bytes, BigMsf.MAGIC)) {
            return BigMsf.parse(source, headerView);
        }
        if (headerMatches(bytes, SMALL_MAGIC)) {
            throw PdbException.unimplemented("small MSF file format");
        }
        throw PdbException.of(PdbException.Kind.UNRECOGNIZED_FILE_FORMAT, "Not a recognized PDB file");
    }

    private static boolean headerMatches(byte[] actual, byte[] expected) {
        if (actual.length < expected.length) return false;
        for (int i = 0; i < expected.length; i++) {
            if (actual[i] != expected[i]) return false;
        }
        return true;
    }
}
