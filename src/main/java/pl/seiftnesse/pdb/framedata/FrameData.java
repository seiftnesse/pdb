package pl.seiftnesse.pdb.framedata;

import pl.seiftnesse.pdb.common.PdbInternalRva;
import pl.seiftnesse.pdb.common.StringRef;

public record FrameData(
        FrameType type,
        PdbInternalRva codeStart,
        int codeSize,
        int localsSize,
        int paramsSize,
        int prologSize,
        int savedRegsSize,
        Integer maxStackSize,
        boolean hasStructuredEh,
        boolean hasCppEh,
        boolean isFunctionStart,
        boolean usesBasePointer,
        StringRef program
) {
}
