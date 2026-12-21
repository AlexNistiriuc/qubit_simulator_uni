#!/bin/sh
# Compila tesina.tex con pdfLaTeX (due passaggi) e copia il PDF in output/pdf.
set -eu
cd "$(dirname -- "$0")"
mkdir -p target/latex output/pdf
for pass in 1 2; do
    pdflatex -interaction=nonstopmode -halt-on-error -output-directory=target/latex tesina.tex >/dev/null
done
cp target/latex/tesina.pdf output/pdf/tesina.pdf
echo "PDF: output/pdf/tesina.pdf"
