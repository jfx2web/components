package jfx2web;

import java.util.ArrayList;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

/** A node's list of transforms, and what keeps its element's CSS in step with them. */
final class Transforms {
    final ObservableList<Transform> list = FXCollections.observableList(new ArrayList<Transform>());
    private final Node node;
    private final Runnable changed = this::apply;

    Transforms(Node node) {
        this.node = node;
        list.addListener((ListChangeListener<Transform>) c -> {
            while (c.next()) {
                for (var gone : c.getRemoved()) gone.unfollow(changed);
                for (var added : c.getAddedSubList()) added.follow(changed);
            }
            apply();
        });
        node.whenShown(el -> apply());
    }

    /** Also after a shape was drawn again: its coordinates may begin elsewhere. */
    final void apply() {
        if (node.element == null) return;
        var css = "";
        for (var transform : list) css += transform.css() + " ";
        double x = 0, y = 0;
        if (node instanceof Graphic g) {
            x = g.originX;
            y = g.originY;
        }
        Looks.transforms(node.element, css, x, y);
    }
}
