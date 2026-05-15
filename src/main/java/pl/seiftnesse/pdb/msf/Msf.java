package pl.seiftnesse.pdb.msf;

import pl.seiftnesse.pdb.PdbException;

public interface Msf {

    Stream get(int streamNumber, Integer limit) throws PdbException;

    default Stream get(int streamNumber) throws PdbException {
        return get(streamNumber, null);
    }
}
