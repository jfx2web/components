package jfx2web.demo;

import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import static jfx2web.demo.BaseMain.*;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import jfx2web.*;

/** Timeline, the transitions and the animation timer. */
final class BaseMoves {
    static Node build() {
        var mover = box("mover", "tile");
        var moved = label("moved", "");
        var slide = new TranslateTransition(millis(1000), mover);
        slide.setFromX(0);
        slide.setToX(200);
        slide.setInterpolator(Interpolator.LINEAR);
        slide.setOnFinished(e -> moved.setText("finished " + (int) mover.getTranslateX() + " " + slide.getStatus()));
        var play = button("play", "play", slide::play);
        var pause = button("pause", "pause", slide::pause);

        var back = button("back", "back from half", () -> {
            slide.setRate(-1);
            slide.playFrom(millis(500));
        });
        var seq = box("seq", "tile");
        var order = label("order-log", "");
        var fade = new FadeTransition(millis(100));
        fade.setToValue(0.2);
        fade.setOnFinished(e -> order.setText(order.getText() + "fade " + seq.getOpacity() + ";"));
        var turn = new RotateTransition(millis(100));
        turn.setByAngle(90);
        var grow = new ScaleTransition(millis(100));
        grow.setToX(2);
        var pauseFor = new PauseTransition(millis(100));
        pauseFor.setOnFinished(e -> order.setText(order.getText() + "pause " + (int) seq.getRotate() + ";"));
        var all = new SequentialTransition(seq, fade, pauseFor, new ParallelTransition(turn, grow));
        all.setOnFinished(e -> order.setText(order.getText() + "all " + (int) seq.getRotate() + " " + seq.getScaleX() + " " + seq.getOpacity()));
        var run = button("run-seq", "sequence", all::playFromStart);

        var value = new SimpleDoubleProperty(0);
        var ticks = new SimpleIntegerProperty();
        var line = label("line", "");
        var timeline = new Timeline(new KeyFrame(millis(100), e -> ticks.set(ticks.get() + 1), new KeyValue(value, 50)));
        timeline.setCycleCount(3);
        timeline.setAutoReverse(true);
        timeline.setOnFinished(e -> line.setText("ticks " + ticks.get() + " value " + (int) value.get() + " " + (int) timeline.getTotalDuration().toMillis()));
        var tick = button("tick", "timeline", timeline::playFromStart);

        var frames = label("frames", "0");
        var timer = new FrameCounter(frames);
        var start = button("timer", "timer", timer::start);
        return new VBox(6, box("lane", "row", mover), new HBox(8, play, pause, back, run, tick, start), moved, new HBox(40, seq), order, line, frames);
    }
}

/** Ten frames, then it stops itself. */
final class FrameCounter extends AnimationTimer {
    private final Label shows;
    private long first;
    private int count;

    FrameCounter(Label shows) { this.shows = shows; }

    @Override
    public void handle(long now) {
        if (first == 0) first = now;
        shows.setText(++count + " " + (now - first) / 1_000_000);
        if (count == 10) stop();
    }
}
