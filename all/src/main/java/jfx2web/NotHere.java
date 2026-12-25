package jfx2web;

/** What a member of JavaFX's answers that jfx2web does not have yet. */
public final class NotHere {
    private NotHere() {}

    public static UnsupportedOperationException yet(String member) {
        return new UnsupportedOperationException(member + " is not in jfx2web yet. You can write it for your app, and tell us about it: https://github.com/jfx2web/jfx2web/issues");
    }
}
