#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

dest="src/test/resources/symbol_server"
mkdir -p "$dest"

curl -L --fail -o "$dest/0ea7c70545374958ad3307514bdfc8642-wntdll.pdb" \
    https://msdl.microsoft.com/download/symbols/wntdll.pdb/0ea7c70545374958ad3307514bdfc8642/wntdll.pdb

curl -L --fail -o "$dest/3844dbb920174967be7aa4a2c20430fa2-ntkrnlmp.pdb" \
    https://msdl.microsoft.com/download/symbols/ntkrnlmp.pdb/3844dbb920174967be7aa4a2c20430fa2/ntkrnlmp.pdb
