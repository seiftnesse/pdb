# pdb-parser

[![CI](https://github.com/seiftnesse/pdb-parser/actions/workflows/ci.yml/badge.svg)](https://github.com/seiftnesse/pdb-parser/actions/workflows/ci.yml)
![JDK 21](https://img.shields.io/badge/JDK-21-blue)

A Java library for parsing Microsoft PDB (Program Database) files. PDBs contain
debugging information produced by most compilers that target Windows - symbols,
types, modules, line mappings, frame data, and so on.

This is a port of the Rust crate [`willglynn/pdb`](https://github.com/willglynn/pdb)
(v0.8.0) to Java 21. The Rust crate is itself based on Microsoft's
[publicly-released documentation](https://github.com/Microsoft/microsoft-pdb).

The PDB format is full of... history, including support for 16-bit executables,
COBOL user-defined types, and many other features. `pdb-parser` doesn't understand
everything in the format, but it covers enough to be useful for typical programs
compiled today.

For a roadmap of planned enhancements (GSI/PSI hash indexes, MSFZ container,
`S_DEFRANGE_*`, etc.), see [`ROADMAP.md`](./ROADMAP.md).

## Design

The design goals are the same as the upstream Rust crate:

- The parser works with the original data as it's formatted on-disk as long
  as possible - `byte[]` + offset/length, no eager copying.
- Only parse what you ask. Streams are decoded lazily.
- No dependency on Windows, the DIA SDK, or the host's native byte ordering.

## Requirements

- JDK 21
- Gradle (a wrapper is included: `./gradlew` / `gradlew.bat`)

## Usage example

```java
import pl.seiftnesse.pdb.Pdb;
import pl.seiftnesse.pdb.PdbException;
import pl.seiftnesse.pdb.common.Rva;
import pl.seiftnesse.pdb.omap.AddressMap;
import pl.seiftnesse.pdb.symbol.Symbol;
import pl.seiftnesse.pdb.symbol.SymbolData;
import pl.seiftnesse.pdb.symbol.SymbolIter;
import pl.seiftnesse.pdb.symbol.SymbolTable;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        try (Pdb pdb = Pdb.open(Path.of("foo.pdb"))) {
            SymbolTable symbolTable = pdb.globalSymbols();
            AddressMap addressMap = pdb.addressMap();

            SymbolIter symbols = symbolTable.iter();
            Symbol symbol;
            while ((symbol = symbols.next()) != null) {
                SymbolData data;
                try {
                    data = symbol.parse();
                } catch (PdbException ignored) {
                    continue;
                }
                if (data instanceof SymbolData.PublicSymbol pub && pub.function()) {
                    Rva rva = addressMap.pdbInternalSectionOffsetToRva(pub.offset());
                    System.out.println((rva != null ? rva : new Rva(0)) + " is " + pub.name());
                }
            }
        }
    }
}
```

## What's ported

Currently covers everything from the upstream Rust crate's `v0.8.0` release:

| Area | Package | Notes |
|---|---|---|
| MSF container (big variant) | `pl.seiftnesse.pdb.msf` | Read-only. Small MSF (pre-7.0) not implemented (same as upstream). |
| PDB Information Stream | `pl.seiftnesse.pdb.pdbi` | GUID, age, named streams |
| Type Information (TPI) | `pl.seiftnesse.pdb.tpi` | 22 type leaves: Class, Member, MFunction, Procedure, Pointer, Modifier, Enumerate, Enumeration, Array, Union, Bitfield, FieldList, ArgumentList, MethodList, etc. |
| Id Information (IPI) | `pl.seiftnesse.pdb.tpi` | `LF_FUNC_ID`, `LF_MFUNC_ID`, `LF_BUILDINFO`, `LF_SUBSTR_LIST`, `LF_STRING_ID`, `LF_UDT_SRC_LINE`, `LF_UDT_MOD_SRC_LINE` |
| Debug Information (DBI) | `pl.seiftnesse.pdb.dbi` | Header, modules, section contributions, extra streams |
| Module Info (MODI) + C13 line info | `pl.seiftnesse.pdb.modi` | LineProgram, InlineeLines, FileChecksums, CrossModule imports/exports |
| Symbol stream | `pl.seiftnesse.pdb.symbol` | ~30 symbol kinds, including `S_BUILDINFO`, `S_INLINESITE`, `S_LOCAL`, BinaryAnnotation decompression |
| PE section headers | `pl.seiftnesse.pdb.pe` | `IMAGE_SECTION_HEADER`, `SectionCharacteristics` |
| OMAP address translation | `pl.seiftnesse.pdb.omap` | `AddressMap`, range iteration, RVA ↔ section offset |
| String table | `pl.seiftnesse.pdb.strings` | `/names` named stream |
| Frame data | `pl.seiftnesse.pdb.framedata` | Old FPO + new framedata |

Not yet ported:

- `S_DEFRANGE_*` family, `S_FRAMEPROC`, `S_CALLSITEINFO`, `S_HEAPALLOCSITE`,
  `S_ENVBLOCK`, `S_FILESTATIC`, `S_CALLEES`/`S_CALLERS`, `S_INLINESITE2`
- `LF_VTSHAPE`, `LF_VFTABLE` parsing (constants defined, parser throws)
- `LF_CLASS2`/`LF_STRUCTURE2`/`LF_UNION2`/`LF_INTERFACE2` (modern MSVC)
- GSI / PSI hash indexes (currently linear scan)
- TPI hash stream (type-by-name lookup)
- MSFZ (compressed container introduced by Microsoft in 2024)
- Write support

## Rust ↔ Java type mapping

| Rust | Java 21 |
|---|---|
| `Result<T, Error>` | throw `PdbException` |
| `Option<T>` | nullable internally, `Optional<T>` on public API where useful |
| `enum` with payload (e.g. `SymbolData`, `TypeData`, `IdData`, `Variant`) | `sealed interface` + `record` per variant |
| C-like `enum` (`MachineType`, `PrimitiveKind`, `CPUType`, ...) | Java `enum` with `static fromRaw(int)` |
| Newtype `Rva(u32)`, `TypeIndex(u32)` | `record Rva(int value)` etc. |
| `&[u8]` | `byte[]` + offset/length (`ParseBuffer`) |
| `RawString<'b>` | `RawString(byte[] data, int offset, int length)` |
| `FallibleIterator` | `PdbIterator<T>` - `T next() throws PdbException`, `null` = end |

Lifetimes are dropped - the ownership graph is straightforward and `Pdb` owns
its underlying `Source`. All multi-byte values are read little-endian regardless
of the host's byte ordering.

## Building and testing

```bash
./gradlew build           # compile + test
./gradlew test            # tests only
```

A `foo.pdb` / `foo.exe` fixture from the upstream Rust crate is bundled in
`src/test/resources/`. The optional `wntdll.pdb` and `ntkrnlmp.pdb` integration
tests will be skipped (`assumeTrue`) unless you place those files in
`src/test/resources/symbol_server/`. Fetch them with:

```bash
./scripts/download-fixtures.sh        # bash
.\scripts\download-fixtures.bat       # cmd
```

## Acknowledgements

- [`willglynn/pdb`](https://github.com/willglynn/pdb) - the Rust crate this is ported from
- [`Microsoft/microsoft-pdb`](https://github.com/Microsoft/microsoft-pdb) - Microsoft's reference C++ code
- [`microsoft/pdb-rs`](https://github.com/microsoft/pdb-rs) - Microsoft's newer official Rust implementation (reference for the roadmap)
