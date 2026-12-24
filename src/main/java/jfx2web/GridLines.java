package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** One empty box with a border for every cell of a grid, behind nothing and in nobody's way. */
final class GridLines {
    private GridLines() {}

    @JSBody(params = {"grid", "columns", "rows"}, script = "grid.querySelectorAll(':scope > .grid-line').forEach(function (old) { old.remove(); });"
        + "for (var row = 1; columns > 0 && row <= rows; row++) for (var column = 1; column <= columns; column++) {"
        + " var cell = document.createElement('div'); cell.className = 'grid-line';"
        + " cell.style.cssText = 'grid-area:' + row + '/' + column + ';align-self:stretch;justify-self:stretch;pointer-events:none;outline:1px solid #666';"
        + " grid.appendChild(cell); }")
    static native void draw(JSObject grid, int columns, int rows);
}
