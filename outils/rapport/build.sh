#!/usr/bin/env bash
# Régénère rapport/Rapport_Projet_JPA.pdf et .docx à partir de RAPPORT.md
# Prérequis : pandoc, Node.js, Chrome, et "npm install" dans outils/schema-diagram
set -euo pipefail
cd "$(dirname "$0")/../.."

TMP_HTML="rapport/.rapport.tmp.html"
pandoc RAPPORT.md -s --toc --toc-depth=2 -V toc-title="Sommaire" \
  --include-before-body=outils/rapport/entete.html \
  --css outils/rapport/rapport.css --embed-resources --resource-path=. \
  -o "$TMP_HTML"
node outils/rapport/html2pdf.mjs "$TMP_HTML" rapport/Rapport_Projet_JPA.pdf
rm -f "$TMP_HTML"

pandoc RAPPORT.md --toc --toc-depth=2 -V toc-title="Sommaire" --resource-path=. \
  -o rapport/Rapport_Projet_JPA.docx
echo "Rapport régénéré dans rapport/"
