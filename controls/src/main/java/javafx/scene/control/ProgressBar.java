package javafx.scene.control;

import jfx2web.Bind;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import luvx.mutable.MutableElement_I;
import jfx2web.modena.ProgressBarCss;

/** A progress display as a bar in a track. */
public class ProgressBar extends ProgressIndicator {
    /** JavaFX's skin, not modena, moves an indeterminate bar: 60 wide, from outside on the left to outside on the right and, mirrored, back. */
    private static final String SWEEP = "@keyframes fx-sweep{0%{left:0;translate:-100% 0;scale:-1 1}50%{left:100%;translate:0 0;scale:-1 1}"
        + "50.01%{left:100%;translate:0 0;scale:1 1}100%{left:0;translate:-100% 0;scale:1 1}}"
        + ".progress-bar[data-fx~=indeterminate]{overflow:hidden}"
        + ".progress-bar[data-fx~=indeterminate]>.bar{width:60px;animation:fx-sweep 4s linear infinite}";

    public ProgressBar() { this(INDETERMINATE_PROGRESS); }

    public ProgressBar(double progress) {
        super(progress);
        getStyleClass().setAll("progress-bar");
        Theme.needs("progress-bar", ProgressBarCss::rules);
    }

    @Override
    protected MutableElement_I<?> web_render() {
        return web_progressElement(Bind.element("sweep", el -> Theme.always("jfx2web-progress-bar", SWEEP)), div(class_("track")),
            div(class_("bar"), Bind.style("width", progress.map(p -> p.doubleValue() < 0 ? null : web_fraction() * 100 + "%"))));
    }
}
