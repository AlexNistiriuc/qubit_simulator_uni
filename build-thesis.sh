#!/bin/sh
# Compile the editable thesis source and retain logs in target/latex.
# Optional: TECTONIC_BIN=/path/to/tectonic ./build-thesis.sh
set -eu
cd "$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
mkdir -p target/latex output/pdf
if [ -n "${TECTONIC_BIN:-}" ]; then
    "$TECTONIC_BIN" --untrusted --keep-logs --keep-intermediates -o target/latex tesina.tex
elif command -v tectonic >/dev/null 2>&1; then
    tectonic --untrusted --keep-logs --keep-intermediates -o target/latex tesina.tex
elif command -v pdflatex >/dev/null 2>&1; then
    pdflatex -interaction=nonstopmode -halt-on-error -output-directory=target/latex tesina.tex
    pdflatex -interaction=nonstopmode -halt-on-error -output-directory=target/latex tesina.tex
else
    echo 'Compilatore LaTeX assente: configura TECTONIC_BIN, installa LaTeX o usa Overleaf.' >&2
    exit 1
fi
cp target/latex/tesina.pdf output/pdf/tesina.pdf
printf '%s\n' 'PDF: output/pdf/tesina.pdf'
