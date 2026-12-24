package jfx2web;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;

/** The crossings into JavaScript of the media element: a video element, which plays sound too. */
final class MediaDom {
    private MediaDom() {}


    @JSBody(params = {"source", "events"}, script = "var m = document.createElement('video'); m.preload = 'auto'; m.playsInline = true; "
        + "['loadedmetadata', 'timeupdate', 'playing', 'pause', 'ended', 'waiting'].forEach(function (n) { m.addEventListener(n, function () { events(n, ''); }); }); "
        + "m.addEventListener('error', function () { var e = m.error; events('error', e ? 'media error ' + e.code + ' ' + (e.message || '') : 'media error'); }); "
        + "m.fxEvents = events; m.src = source; return m;")
    static native JSObject create(String source, MediaEvents events);

    @JSBody(params = {"m"}, script = "var p = m.play(); if (p) p.catch(function (e) { if (e.name !== 'AbortError' && e.name !== 'NotSupportedError') "
        + "m.fxEvents('error', 'the browser refused to play: ' + e.name + ': ' + e.message); });")
    static native void play(JSObject m);

    @JSBody(params = {"m"}, script = "m.pause();")
    static native void pause(JSObject m);

    @JSBody(params = {"m"}, script = "return m.currentTime;")
    static native double time(JSObject m);

    @JSBody(params = {"m", "s"}, script = "m.currentTime = s;")
    static native void time(JSObject m, double s);

    @JSBody(params = {"m"}, script = "return m.duration;")
    static native double duration(JSObject m);

    @JSBody(params = {"m"}, script = "return m.videoWidth;")
    static native int width(JSObject m);

    @JSBody(params = {"m"}, script = "return m.videoHeight;")
    static native int height(JSObject m);

    @JSBody(params = {"m"}, script = "return m.paused;")
    static native boolean paused(JSObject m);

    @JSBody(params = {"m"}, script = "return m.ended;")
    static native boolean ended(JSObject m);

    @JSBody(params = {"m", "v"}, script = "m.volume = v;")
    static native void volume(JSObject m, double v);

    @JSBody(params = {"m", "v"}, script = "m.muted = v;")
    static native void mute(JSObject m, boolean v);

    @JSBody(params = {"m", "v"}, script = "m.defaultPlaybackRate = v; m.playbackRate = v;")
    static native void rate(JSObject m, double v);

    @JSBody(params = {"m"}, script = "m.pause(); m.removeAttribute('src'); m.load();")
    static native void release(JSObject m);
}
