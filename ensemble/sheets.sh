#!/usr/bin/env bash
# sheets.sh [regular expression]: every sample's picture in Chrome beside JavaFX's, sixteen samples to a sheet, in
# target/ensemble/pairs (ImageMagick 7: on PATH, or its path in MAGICK). The label carries the share of pixels that differ clearly: a hint where to look, not a verdict.
cd "$(dirname "$0")/../target/ensemble" || exit 1
M=${MAGICK:-magick}
mkdir -p pairs; rm -f pairs/sheet*.png; a=(); n=0; s=0
flush() { [ ${#a[@]} = 0 ] || "$M" montage "${a[@]}" -tile 8x -geometry 400x300+3+3 -background '#999' "pairs/sheet$s.png"; s=$((s+1)); a=(); n=0; }
for f in $(ls shots | grep -E -- "${1:-}"); do
  [ -f "reference/$f" ] || { echo "no reference: $f"; continue; }
  d=$("$M" compare -metric AE -fuzz 20% "shots/$f" "reference/$f" null: 2>&1 | awk '{printf "%.1f", $1/4800}')
  name=${f%.png}; name=${name#*_}; a+=(-label "$name $d%" "shots/$f" -label "JavaFX" "reference/$f"); n=$((n+1))
  echo "$d $f"; [ $n = 16 ] && flush
done; flush
