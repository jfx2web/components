package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** The crossings into JavaScript of the media element: a video element, which plays sound too. */
public final class MediaDom {
    private MediaDom() {}

    /** The browser's analyser on the element's sound, read some times a second; the element keeps its one audio source. */
    @JSBody(params = {"m", "interval", "bands", "threshold", "told"}, script = "var state = m.fxSound; if (!state) { var context = new AudioContext(); "
        + "state = m.fxSound = {context: context, source: context.createMediaElementSource(m)}; state.source.connect(context.destination); m.addEventListener('playing', function () { context.resume(); }); } "
        + "var analyser = state.context.createAnalyser(), size = 32; while (size < bands * 2 && size < 32768) size *= 2; analyser.fftSize = size; analyser.smoothingTimeConstant = 0; "
        + "state.source.connect(analyser); var data = new Float32Array(analyser.frequencyBinCount); var timer = setInterval(function () { if (m.paused) return; analyser.getFloatFrequencyData(data); "
        + "var loud = new Float32Array(bands); for (var band = 0; band < bands; band++) { var from = Math.floor(band * data.length / bands); loud[band] = Math.max(threshold, isFinite(data[from]) ? data[from] : threshold); } "
        + "told(m.currentTime, loud); }, interval * 1000); return {timer: timer, analyser: analyser, source: state.source};")
    public static native JSObject listen(JSObject m, double interval, int bands, int threshold, SpectrumTold told);

    @JSBody(params = {"spectrum"}, script = "clearInterval(spectrum.timer); spectrum.source.disconnect(spectrum.analyser);")
    public static native void unlisten(JSObject spectrum);

    /** A sound of its own for each play, so that the same clip can sound several times at once. */
    @JSBody(params = {"source", "volume", "rate", "cycles", "playing"}, script = "var a = new Audio(source), left = cycles; a.volume = Math.max(0, Math.min(1, volume)); a.playbackRate = Math.max(0.125, Math.min(8, rate)); "
        + "a.onended = function () { if (left < 0 || --left > 0) { a.currentTime = 0; a.play(); } else playing.delete(a); }; playing.add(a); "
        + "a.play().catch(function (e) { playing.delete(a); console.error('AudioClip: ' + e.message); });")
    public static native void clip(String source, double volume, double rate, int cycles, JSObject playing);

    @JSBody(script = "return new Set();")
    public static native JSObject clips();

    @JSBody(params = {"playing"}, script = "playing.forEach(function (a) { a.pause(); }); playing.clear();")
    public static native void stop(JSObject playing);

    @JSBody(params = {"playing"}, script = "return playing.size > 0;")
    public static native boolean any(JSObject playing);


    @JSBody(params = {"source", "events"}, script = "var m = document.createElement('video'); m.preload = 'auto'; m.playsInline = true; "
        + "['loadedmetadata', 'timeupdate', 'playing', 'pause', 'ended', 'waiting'].forEach(function (n) { m.addEventListener(n, function () { events(n, ''); }); }); "
        + "m.addEventListener('error', function () { var e = m.error; events('error', e ? 'media error ' + e.code + ' ' + (e.message || '') : 'media error'); }); "
        + "m.fxEvents = events; m.src = source; return m;")
    public static native JSObject create(String source, MediaEvents events);

    @JSBody(params = {"m"}, script = "var p = m.play(); if (p) p.catch(function (e) { if (e.name !== 'AbortError' && e.name !== 'NotSupportedError') "
        + "m.fxEvents('error', 'the browser refused to play: ' + e.name + ': ' + e.message); });")
    public static native void play(JSObject m);

    @JSBody(params = {"m"}, script = "m.pause();")
    public static native void pause(JSObject m);

    @JSBody(params = {"m"}, script = "return m.currentTime;")
    public static native double time(JSObject m);

    @JSBody(params = {"m", "s"}, script = "m.currentTime = s;")
    public static native void time(JSObject m, double s);

    @JSBody(params = {"m"}, script = "return m.duration;")
    public static native double duration(JSObject m);

    @JSBody(params = {"m"}, script = "return m.videoWidth;")
    public static native int width(JSObject m);

    @JSBody(params = {"m"}, script = "return m.videoHeight;")
    public static native int height(JSObject m);

    @JSBody(params = {"m"}, script = "return m.paused;")
    public static native boolean paused(JSObject m);

    @JSBody(params = {"m"}, script = "return m.ended;")
    public static native boolean ended(JSObject m);

    @JSBody(params = {"m", "v"}, script = "m.volume = v;")
    public static native void volume(JSObject m, double v);

    @JSBody(params = {"m", "v"}, script = "m.muted = v;")
    public static native void mute(JSObject m, boolean v);

    @JSBody(params = {"m", "v"}, script = "m.defaultPlaybackRate = v; m.playbackRate = v;")
    public static native void rate(JSObject m, double v);

    @JSBody(params = {"m"}, script = "m.pause(); m.removeAttribute('src'); m.load();")
    public static native void release(JSObject m);
}
