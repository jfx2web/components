package luvmlfx;

import static luvml.A.*;
import static luvml.E.*;

import luvx.mutable.MutableElement_I;
import luvsfx.modena.ProgressBarCss;

/** A progress display as a bar in a track. */
public class ProgressBar extends ProgressIndicator {
    public ProgressBar() { this(INDETERMINATE_PROGRESS); }

    public ProgressBar(double progress) {
        super(progress);
        getStyleClass().setAll("progress-bar");
        Theme.needs("progress-bar", ProgressBarCss::rules);
    }

    @Override
    protected MutableElement_I<?> render() {
        return progressElement(div(class_("track")),
            div(class_("bar"), Bind.style("width", progress.map(p -> p.doubleValue() < 0 ? null : fraction() * 100 + "%"))));
    }
}
