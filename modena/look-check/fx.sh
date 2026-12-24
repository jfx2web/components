#!/usr/bin/env bash
# fx.sh <generated.fx.css>: JavaFX drawn with modena's palette plus our generated rules, against JavaFX with its own modena.
# Everything converted must be identical to the pixel; what is not converted yet differs.
set -euo pipefail
here=$(cd "$(dirname "$0")" && pwd -W); t=$here/target; m2=$(cygpath -m "$HOME")/.m2/repository/org/openjfx; mp=""; mkdir -p "$t/classes"
for a in base graphics controls; do mp="$mp$m2/javafx-$a/25.0.2/javafx-$a-25.0.2-win.jar;"; done
jrun() { java -Xmx512m -Dglass.win.uiScale=1 -cp "$t/classes" --module-path "$mp" --add-modules javafx.controls --add-exports javafx.controls/com.sun.javafx.scene.control=ALL-UNNAMED --add-opens javafx.controls/javafx.scene.control.skin=ALL-UNNAMED --enable-native-access=javafx.graphics "$@"; }
unzip -p "$m2/javafx-controls/25.0.2/javafx-controls-25.0.2-win.jar" com/sun/javafx/scene/control/skin/modena/modena.css | sed '/BUTTON LIKE THINGS/,$d' > "$t/ours.css"
cat "$1" >> "$t/ours.css"
ref=$t/ref-modena-$(cat "$here"/src/lookcheck/{Specimen,Specimens,DataSpecimens,ChartSpecimens,TableSpecimens,FieldSpecimens,Reference}.java | sha1sum | cut -c1-12)
if [ ! -f "$t/classes/built" ] || [ -n "$(find "$here/src" -newer "$t/classes/built" -name '*.java')" ]; then
  javac -J-Xmx512m -d "$t/classes" --module-path "$mp" --add-modules javafx.controls --add-exports javafx.controls/com.sun.javafx.scene.control=ALL-UNNAMED --add-opens javafx.controls/javafx.scene.control.skin=ALL-UNNAMED "$here"/src/lookcheck/*.java; touch "$t/classes/built"
fi
rm -rf "$t/fx-ours" "$t/fx-out"
jrun lookcheck.Reference "$t/fx-ours" "$t/ours.css" 2>&1 | grep -iE 'css|warn|specimens' | head -20 &
[ -f "$ref/specimens.json" ] || jrun lookcheck.Reference "$ref"
wait
jrun lookcheck.Compare "$ref" "$t/fx-ours" "$t/fx-out"
