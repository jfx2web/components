package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import luvx.Frag_I;
import org.teavm.jso.JSObject;

/** A tree row's arrow and the state words of the row. */
final class Disclosure {
    private Disclosure() {}

    static Frag_I<?> arrow(Runnable toggle) {
        return div(class_("tree-disclosure-node"), div(class_("arrow")), onclick(e -> {
            e.stopPropagation();
            toggle.run();
        }), ondblclick(e -> e.stopPropagation()));
    }

    static void toggle(TreeItem<?> item) { if (item != null && !item.isLeaf()) item.setExpanded(!item.isExpanded()); }

    /** How deep the item is and whether it is open. */
    static void shape(JSObject row, TreeItem<?> item, int level) {
        var leaf = item.isLeaf();
        Dom.style(row, "--fx-level", String.valueOf(level));
        Dom.word(row, "data-fx", "leaf", leaf);
        Dom.word(row, "data-fx", "expanded", !leaf && item.isExpanded());
        Dom.word(row, "data-fx", "collapsed", !leaf && !item.isExpanded());
        Dom.attr(row, "aria-level", String.valueOf(level + 1));
        Dom.attr(row, "aria-expanded", leaf ? null : String.valueOf(item.isExpanded()));
    }
}
