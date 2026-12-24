package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;
import static luvml.A.*;
import static luvml.E.*;
import static luvml.Frags.*;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.value.ObservableValue;
import luvx.Frag_I;
import luvx.mutable.MutableElement_I;
import luvsfx.modena.ProgressIndicatorCss;

/** A round progress display: progress from 0 to 1, or below 0 while the amount is not known. */
public class ProgressIndicator extends Control {
    public static final double INDETERMINATE_PROGRESS = -1;
    final DoubleProperty progress = new SimpleDoubleProperty(this, "progress");
    final ReadOnlyBooleanWrapper indeterminate = new ReadOnlyBooleanWrapper(this, "indeterminate");

    /** JavaFX's skin turns the twelve segments one step at a time. */
    private static final String SPIN = "@keyframes fx-spin{to{rotate:360deg}}.progress-indicator>.spinner{animation:fx-spin 1.2s steps(12) infinite}";

    @Override boolean traversableByDefault() { return false; }

    public ProgressIndicator() { this(INDETERMINATE_PROGRESS); }

    public ProgressIndicator(double progress) {
        this.progress.set(progress);
        indeterminate.bind(this.progress.lessThan(0));
        getStyleClass().add("progress-indicator");
        Theme.needs("progress-indicator", ProgressIndicatorCss::rules);
    }

    @Override
    protected MutableElement_I<?> render() {
        var segments = frags();
        for (var i = 0; i < 12; i++) segments.____(div(class_("segment segment" + i)));
        var complete = progress.map(p -> p.doubleValue() >= 1);
        whenShown(el -> Layouts.onSize(el, "scale", () -> scale(el)));
        return progressElement(
            div(class_("determinate-indicator"), shown(indeterminate.not()),
                div(class_("indicator")), div(class_("progress")), div(class_("tick"), shown(complete)),
                span(class_("percentage"), Bind.text(progress.map(p -> p.doubleValue() >= 1 ? "Done" : (int) (fraction() * 100) + "%")))),
            div(class_("spinner"), shown(indeterminate), segments, new OnAttach("spin", el -> Js.sheetOnce("jfx2web-progress-indicator", SPIN))));
    }

    /** The pie fills the indicator's room above the text, as JavaFX's skin does; its parts are in em of 12 px, 22 px across. */
    @JSBody(params = {"el"}, script = "var pie = el.querySelector(':scope > .determinate-indicator'); if (!pie || !pie.offsetWidth) return;"
        + "var room = Math.min(el.clientWidth, el.clientHeight - 17), size = room / 22 * 12, text = pie.querySelector('.percentage');"
        + "if (room <= 24) { pie.style.fontSize = ''; text.style.fontSize = ''; pie.style.marginBottom = ''; return; }"
        + "pie.style.fontSize = size + 'px'; text.style.fontSize = '12px'; pie.style.margin = '0 auto 15px';")
    private static native void scale(JSObject el);

    /** The root both kinds share: the role, the pseudo-classes and the fraction as --fx-progress. */
    final MutableElement_I<?> progressElement(Frag_I<?>... inside) {
        return div(frags(inside), role("progressbar"), ariaValuemin("0"), ariaValuemax("1"),
            Bind.attr("aria-valuenow", progress.map(p -> p.doubleValue() < 0 ? null : fraction())),
            Bind.style("--fx-progress", progress.map(p -> p.doubleValue() < 0 ? null : fraction())),
            Pseudo.of("indeterminate", indeterminate), Pseudo.of("determinate", indeterminate.not()));
    }

    final double fraction() { return Math.max(0, Math.min(1, getProgress())); }

    private static Binding shown(ObservableValue<Boolean> on) {
        return Bind.style("display", on.map(v -> v ? null : "none"));
    }

    public final DoubleProperty progressProperty() { return progress; }
    public final double getProgress() { return progress.get(); }
    public final void setProgress(double value) { progress.set(value); }
    public final ReadOnlyBooleanProperty indeterminateProperty() { return indeterminate.getReadOnlyProperty(); }
    public final boolean isIndeterminate() { return indeterminate.get(); }
}
