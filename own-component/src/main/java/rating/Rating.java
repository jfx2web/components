package rating;

import static luvml.A.*;
import static luvml.E.*;
import static luvml.Frags.*;

import java.util.List;
import javafx.beans.property.*;
import jfx2web.*;
import luvml.DomEvent;
import luvx.mutable.MutableElement_I;

/** Stars to pick from, by mouse or with the arrow keys, and any node after them. */
public class Rating extends Control {
    final IntegerProperty rating = new SimpleIntegerProperty(this, "rating");
    final ObjectProperty<Node> caption = new SimpleObjectProperty<>(this, "caption");
    final int max;
    private final Slot after = new Slot("caption");

    public Rating(int max) {
        this.max = max;
        getStyleClass().add("rating");
        Theme.needs("rating", RatingCss::rules);
        Theme.always("rating-pop", RatingCss.POP);
        caption.addListener((o, was, now) -> after.show(now));
        hold(after);
    }

    @Override protected List<? extends Node> inside() { return List.of(after); }

    @Override
    protected MutableElement_I<?> render() {
        var stars = frags();
        for (var i = 1; i <= max; i++) {
            var star = i;
            stars.____(span(class_("star"), Bind.pseudoClass("full", rating.greaterThanOrEqualTo(star)), onclick(() -> rate(star))));
        }
        return div(attr("role", "slider"), attr("aria-valuemin", "0"), attr("aria-valuemax", String.valueOf(max)), Bind.attr("aria-valuenow", rating),
            Bind.attr("tabindex", disableProperty().map(d -> d ? "-1" : "0")), Bind.pseudoClass("empty", rating.isEqualTo(0)),
            onkeydown(this::key), stars, after.fragment());
    }

    private void rate(int stars) {
        if (!isDisable()) setRating(Math.max(0, Math.min(max, stars)));
    }

    private void key(DomEvent e) {
        switch (e.key()) {
            case "ArrowRight", "ArrowUp" -> rate(getRating() + 1);
            case "ArrowLeft", "ArrowDown" -> rate(getRating() - 1);
            default -> { return; }
        }
        e.preventDefault();
    }

    public final IntegerProperty ratingProperty() { return rating; }
    public final int getRating() { return rating.get(); }
    public final void setRating(int value) { rating.set(value); }
    public final ObjectProperty<Node> captionProperty() { return caption; }
    public final Node getCaption() { return caption.get(); }
    public final void setCaption(Node value) { caption.set(value); }
}
