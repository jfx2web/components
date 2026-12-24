#!/usr/bin/env bash
# look.sh              the web look against real JavaFX; report in look-check/target/out/index.html
# look.sh --base '#333' the same with another base colour on both sides
# look.sh --fx         the other direction: JavaFX drawn with our generated stylesheet over modena, against plain modena
# Compiles with javac (about 2 s); the unit tests are mvn's: mvn -o test
set -e; cd "$(dirname "$0")"
[ -f target/cp.txt ] || MAVEN_OPTS=-Xmx512m mvn -q -o dependency:build-classpath -Dmdep.outputFile=target/cp.txt
cp="$(cat target/cp.txt)"; o=target/look-classes; mkdir -p $o
javac -J-Xmx256m -nowarn --release 21 -d $o -cp "$cp" $(find src/main/java -name '*.java') src/test/java/jfx2web/css/PrintSheets.java
base=; [ "$1" = --base ] && base=$2
java -Xmx128m -XX:TieredStopAtLevel=1 -cp "$o;$cp" jfx2web.css.PrintSheets $base
if [ "$1" = --fx ]; then bash look-check/fx.sh "$PWD/target/modena.fx.css"; else bash look-check/run.sh target/look.html "" $base | grep -v missing; fi
