package javafx.scene.media;

import jfx2web.MediaDom;

import org.teavm.jso.JSObject;

/** A short sound, played at once and as often as wanted, also over itself. No balance, pan or priority. */
public final class AudioClip {
    public static final int INDEFINITE = -1;
    private final String source;
    private final JSObject playing = MediaDom.clips();
    private double volume = 1, rate = 1;
    private int cycles = 1;

    public AudioClip(String source) { this.source = source; }

    public void play() { play(volume); }
    public void play(double volume) { MediaDom.clip(source, volume, rate, cycles, playing); }
    public void stop() { MediaDom.stop(playing); }
    public boolean isPlaying() { return MediaDom.any(playing); }
    public String getSource() { return source; }
    public double getVolume() { return volume; }
    public void setVolume(double value) { volume = value; }
    public double getRate() { return rate; }
    public void setRate(double value) { rate = value; }
    public int getCycleCount() { return cycles; }
    public void setCycleCount(int value) { cycles = value; }
}
