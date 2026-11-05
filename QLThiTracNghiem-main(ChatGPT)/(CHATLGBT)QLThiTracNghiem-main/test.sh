#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "$0")"
mkdir -p out-test
compiler=(javac)
if ! command -v javac >/dev/null 2>&1; then compiler=(java com.sun.tools.javac.Main); fi
"${compiler[@]}" --release 17 -encoding UTF-8 -Xlint:all -d out-test src/tracnghiem/*.java tests/tracnghiem/*.java
java -Dfile.encoding=UTF-8 -cp out-test tracnghiem.KiemThuHoiQuy
