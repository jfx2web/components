package jfx2web;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Node;

import javafx.beans.value.WritableValue;
import javafx.util.Duration;

/** The animations of a chart: a value moving to its new one, a node appearing or going. */
public final class Glide {
    private Glide() {}

    public static <T> Timeline to(Timeline running, WritableValue<T> value, T target) {
        if (running != null) running.stop();
        var move = new Timeline(new KeyFrame(Duration.millis(700), new KeyValue(value, target, Interpolator.EASE_BOTH)));
        move.play();
        return move;
    }

    public static FadeTransition fade(Node node, double from, double to) {
        var fade = new FadeTransition(Duration.millis(500), node);
        fade.setFromValue(from);
        fade.setToValue(to);
        node.setOpacity(from);
        fade.play();
        return fade;
    }
}
