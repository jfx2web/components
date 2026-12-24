#!/usr/bin/env bash
# reference.sh [text]: real JavaFX draws the samples of the last build (or those containing the text) into
# target/ensemble/reference/*.png. Jars from ~/.m2. A sample that JavaFX itself cannot draw is printed.
cd "$(dirname "$0")/.." || exit 1
o=target/ensemble; e=${ENSEMBLE_SRC:-D:/user/github-mirror/openjdk/jfx/apps/samples/Ensemble8/src/samples}; v=${JAVAFX_VERSION:-25.0.2}
m2=$(cd ~/.m2/repository/org/openjfx && pwd -W)
mods=; for a in base graphics controls media web fxml swing; do mods="$mods$m2/javafx-$a/$v/javafx-$a-$v-win.jar;"; done
jdkjs=$(ls "$m2"/jdk-jsobject/*/jdk-jsobject-*.jar 2>/dev/null | tail -1); [ -n "$jdkjs" ] && mods="$mods$jdkjs;"
rm -rf $o/fx $o/reference; mkdir -p $o/fx/classes $o/reference
cp -r "$e/java/." $o/fx/src
[ -f $o/built.txt ] || { echo "build first: node ensemble/build.mjs"; exit 1; }
grep -E -- "${1:-}" $o/built.txt > $o/fx/list.txt
cp -r "$e/resources/." $o/fx/classes
find $o/fx/src/ensemble/samples -name '*.java' > $o/fx/files.txt
m=javafx.controls,javafx.web,javafx.media,javafx.fxml,javafx.swing
javac -J-Xmx512m -nowarn -proc:none -d $o/fx/classes --module-path "$mods" --add-modules $m ensemble/reference/Reference.java @$o/fx/files.txt || exit 1
(cd $o && java -Xmx768m -Dglass.win.uiScale=1 --module-path "$mods" --add-modules $m --enable-native-access=javafx.graphics,javafx.media,javafx.web -cp fx/classes Reference fx/list.txt reference 2>&1 | grep -v '^WARNING' | head -60)
echo "reference pictures: $(ls $o/reference | wc -l) of $(wc -l < $o/fx/list.txt)"
