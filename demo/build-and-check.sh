# compiles with javac first (seconds), then builds the demos and runs every browser check; stops at the first failure
cd "$(dirname "$0")/.."; cp=target/cp.txt; mkdir -p target/quick
[ -f $cp ] && [ $cp -nt pom.xml ] || mvn -q -o dependency:build-classpath -Dmdep.outputFile=target/cp.txt
javac -J-Xmx384m -nowarn --release 21 -proc:none -d target/quick -cp "$(cat $cp)" $(find src/main/java demo/src/main/java -name '*.java') 2>&1 | grep -A2 'error:' | head -40; [ ${PIPESTATUS[0]} = 0 ] || exit 1
[ -n "$QUICK" ] && { echo compiled; exit 0; }
mvn -q -o install > target/m1.txt 2>&1 || { grep ERROR target/m1.txt | head -12; exit 1; }
(cd own-component; mkdir -p target; mvn -q -o package > ../target/m3.txt 2>&1) || { grep ERROR target/m3.txt | head -12; exit 1; }
cd demo; mkdir -p target; mvn -q -o package > ../target/m2.txt 2>&1 || { grep ERROR ../target/m2.txt | head -12; exit 1; }
for f in hello gallery popups data base graphics graphics2 fields more core charts; do echo "$f $(wc -c < target/web/js/$f.js) gz $(gzip -9c target/web/js/$f.js | wc -c)"; done
bash browser-checks/all.sh
