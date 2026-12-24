package jfx2web;

/** Told the loudness of a {@link MediaPlayer}'s sound by frequency, some times a second. */
@FunctionalInterface
public interface AudioSpectrumListener {
    void spectrumDataUpdate(double timestamp, double duration, float[] magnitudes, float[] phases);
}
