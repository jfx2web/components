package jfx2web;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import org.teavm.jso.JSObject;

/**
 * JavaFX's VirtualFlow idea, shared by the list, table and tree views: only the rows in sight (and a few around them) are
 * in the page, between two spacers that stand for the rest, and cells are handed other items through updateItem. Rows
 * have one height, measured once from the first row, or fixedCellSize: the only measurement in jfx2web. A view without a
 * height limit grows until every row is in sight, and so shows all of them.
 */
final class VirtualFlow<E, C extends IndexedCell<?>> {
    static final int UNMEASURED = 40, AROUND = 8;
    final Supplier<ObservableList<E>> items;
    final Supplier<C> make;
    final BiConsumer<C, E> fill;
    final Consumer<C> mark;
    final String spacerTag;
    final ArrayList<C> cells = new ArrayList<>();
    private final ArrayList<E> shown = new ArrayList<>();
    private final ArrayDeque<C> pool = new ArrayDeque<>();
    private JSObject box, before, after;
    private double measured, fixed, viewport, top;
    private int from;
    /** Draws JavaFX's empty rows below the last one; made when asked for. */
    EmptyRows emptyRows;
    /** Rows side by side: then every row is in the page. */
    boolean across;

    VirtualFlow(Supplier<ObservableList<E>> items, Supplier<C> make, BiConsumer<C, E> fill, Consumer<C> mark, String spacerTag) {
        this.items = items;
        this.make = make;
        this.fill = fill;
        this.mark = mark;
        this.spacerTag = spacerTag;
    }

    void attach(JSObject scroller) {
        if (box != null) return;
        box = scroller;
        before = RowDom.spacer(spacerTag);
        after = RowDom.spacer(spacerTag);
        RowDom.onResize(box, this::resized);
        update();
    }

    /** Reads the size of the view again: when the browser reports a change, and when a popup has just opened. */
    void resized() {
        var height = RowDom.viewport(box);
        if (height <= 0) return;
        viewport = height;
        top = RowDom.scrollTop(box);
        if (measured <= 0 && !cells.isEmpty()) measured = RowDom.height(cells.get(0).element());
        update();
        // without a height limit the spacers have just made the view as tall as all its rows: show them now
        var grown = RowDom.viewport(box);
        if (grown > viewport) {
            viewport = grown;
            update();
        }
    }

    void scrolled() {
        top = RowDom.scrollTop(box);
        update();
    }

    private double rowHeight() { return fixed > 0 ? fixed : measured; }
    void update() { update(null); }
    void fixedCellSize(double size) { fixed = size; update(); }

    /** How many rows PageUp and PageDown move. */
    int page() { return rowHeight() > 0 ? Math.max(1, (int) (viewport / rowHeight()) - 1) : 10; }

    /** After a change of the items. */
    void changed(ListChangeListener.Change<? extends E> change) { update(PutAgain.in(shown, change)); }

    private void update(IdentityHashMap<E, Boolean> again) {
        if (box == null) return;
        var list = items.get();
        var n = list.size();
        var h = across ? 0 : rowHeight();
        int a = 0, b = across ? n : Math.min(n, UNMEASURED);
        if (h > 0 && viewport > 0) {
            var rows = (int) Math.ceil(viewport / h) + AROUND;
            a = Math.max(0, Math.min((int) (top / h) - AROUND, n - rows));
            b = Math.min(n, (int) Math.ceil((top + viewport) / h) + AROUND);
            b = Math.max(b, Math.min(n, a + rows));
        }
        var old = new IdentityHashMap<E, C>();
        var spare = new ArrayDeque<C>();
        for (var i = 0; i < cells.size(); i++) {
            var item = shown.get(i);
            if (again != null && again.containsKey(item)) { spare.add(cells.get(i)); continue; }
            var twice = old.put(item, cells.get(i));
            if (twice != null) spare.add(twice);
        }
        var next = new ArrayList<C>(b - a);
        shown.clear();
        for (var i = a; i < b; i++) {
            var item = list.get(i);
            shown.add(item);
            next.add(old.remove(item));
        }
        spare.addAll(old.values());
        for (var i = 0; i < next.size(); i++) {
            if (next.get(i) != null) continue;
            var cell = spare.isEmpty() ? pool.poll() : spare.poll();
            if (cell == null) cell = make.get();
            if (cell.isEditing()) cell.cancelEdit();
            cell.index.set(a + i);
            fill.accept(cell, shown.get(i));
            next.set(i, cell);
        }
        for (var cell : spare) release(cell);
        while (pool.size() > next.size() + AROUND) pool.poll();
        cells.clear();
        cells.addAll(next);
        from = a;
        show(h, n);
    }

    private void show(double h, int n) {
        var windowed = h > 0 && (from > 0 || from + cells.size() < n);
        var lead = 0;
        if (windowed) {
            Dom.style(before, "height", from * h + "px");
            Dom.style(after, "height", (n - from - cells.size()) * h + "px");
            RowDom.place(box, before, lead++);
        } else Dom.remove(before);
        for (var i = 0; i < cells.size(); i++) {
            var cell = cells.get(i);
            cell.index.set(from + i);
            mark.accept(cell);
            var el = Live.create(cell);
            var height = windowed || fixed > 0;
            Dom.style(el, "height", height && !across ? h + "px" : null);
            Dom.style(el, "width", fixed > 0 && across ? fixed + "px" : null);
            Dom.style(el, "flex", across ? "0 0 auto" : null);
            Dom.style(el, "box-sizing", height ? "border-box" : null);
            RowDom.place(box, el, lead + i);
        }
        if (windowed) RowDom.place(box, after, lead + cells.size());
        else Dom.remove(after);
        if (emptyRows != null) emptyRows.show(box, across ? 0 : rowHeight(), n, lead + cells.size() + (windowed ? 1 : 0));
        Dom.style(box, "overflow-anchor", windowed ? "none" : null);
    }

    private void release(C cell) {
        if (cell.isEditing()) cell.cancelEdit();
        cell.updateItem(null, true);
        cell.index.set(-1);
        cell.selected.set(false);
        cell.rowFocused.set(false);
        Dom.remove(cell.element());
        pool.add(cell);
    }

    /** Only the marks: selection or focus changed, no row did. */
    void mark() { cells.forEach(mark); }

    /** Scrolls until the row is in sight, then lets the browser do the same for the page around the view. */
    void reveal(int index) {
        if (box == null || index < 0) return;
        var h = rowHeight();
        if (h > 0 && viewport > 0) {
            top = RowDom.scrollTop(box);
            var at = index * h;
            if (at < top) RowDom.scrollTop(box, at);
            else if (at + h > top + viewport) RowDom.scrollTop(box, at + h - viewport);
            scrolled();
        }
        var i = index - from;
        if (i >= 0 && i < cells.size()) Dom.scrollIntoView(cells.get(i).element());
    }

    void scrollTo(int index) {
        if (box == null || rowHeight() <= 0) return;
        RowDom.scrollTop(box, Math.max(0, index) * rowHeight());
        scrolled();
    }

    /** New cells for every row: another cell factory, other columns. */
    void rebuild() {
        for (var cell : cells) release(cell);
        cells.clear();
        shown.clear();
        pool.clear();
        update();
    }

    /** Fills every row in the page again. */
    void refresh() {
        for (var i = 0; i < cells.size(); i++) {
            if (cells.get(i).isEditing()) cells.get(i).cancelEdit();
            fill.accept(cells.get(i), shown.get(i));
        }
        mark();
    }
}
