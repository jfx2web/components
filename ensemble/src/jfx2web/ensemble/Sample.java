package jfx2web.ensemble;

import jfx2web.Parent;

/** What Ensemble calls on a sample: createContent, then play and, on leaving, stop. */
record Sample(Content content, Runnable play, Runnable stop) {
    interface Content {
        Parent make() throws Exception;
    }
}
