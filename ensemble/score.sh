#!/usr/bin/env bash
# score.sh [name]: how many of JavaFX's Ensemble samples compile against this checkout when only their imports are changed.
# Plain javac, about 20 s, no lock needed. The report is in target/ensemble: verdict.txt, byfile.txt, errs.txt.
# score.sh charts/bar  prints that sample's (or folder's) errors.
cd "$(dirname "$0")/.."; o=target/ensemble; e=${ENSEMBLE:-/d/user/github-mirror/openjdk/jfx/apps/samples/Ensemble8/src/samples/java}
if [ -n "$1" ]; then grep -A3 -E "samples.${1//\//.}.*error:" $o/errs.txt; exit; fi
rm -rf $o; mkdir -p $o/lib $o/out; cp -r "$e" $o/src; node ensemble/rewrite.mjs $o/src
cp="$(cat target/cp.txt)"; [ -n "$LUVSFX" ] && cp="$LUVSFX;$cp"
javac -J-Xmx384m -nowarn --release 21 -proc:none -d $o/lib -cp "$cp" $(find src/main/java -name '*.java') 2>&1 | grep -A3 error: | head -20
find $o/src -name '*.java' > $o/files.txt
javac -J-Xmx384m -nowarn --release 21 -proc:none -Xmaxerrs 20000 -d $o/out -cp "$o/lib;$cp" @$o/files.txt > $o/errs.txt 2>&1
grep -oE '^[^:]+\.java:[0-9]+: error' $o/errs.txt | tr '\\' '/' | sed 's/:.*//' | sort | uniq -c | sort -rn > $o/byfile.txt
find $o/src -name '*App.java' | while read -r a; do d=$(dirname "$a"); n=$(grep "$d/" $o/byfile.txt | awk '{s+=$1}END{print s+0}'); echo "$n ${d#*ensemble/samples/}"; done | sort -n > $o/verdict.txt
echo "compile unchanged: $(grep -c '^0 ' $o/verdict.txt) of $(wc -l < $o/verdict.txt); errors left: $(grep -c 'error:' $o/errs.txt)"
