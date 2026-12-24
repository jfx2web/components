package jfx2web.emul.logging;

/** Browser stand-in for javafx.base's logger: TeaVM lacks System.Logger, so this keeps the API and prints only warnings and errors. */
public class PlatformLogger {
    public enum Level { ALL, FINEST, FINER, FINE, INFO, WARNING, SEVERE, OFF }

    private static final PlatformLogger ONE = new PlatformLogger();
    private boolean enabled = true;

    protected PlatformLogger() { }

    protected PlatformLogger(System.Logger ignored) { }

    public static synchronized PlatformLogger getLogger(String name) { return ONE; }
    public String getName() { return "javafx"; }
    public boolean isLoggable(Level level) { return enabled && level.ordinal() >= Level.WARNING.ordinal(); }
    public void severe(String m) { print("SEVERE", m, null); }
    public void severe(String m, Throwable t) { print("SEVERE", m, t); }
    public void severe(String m, Object... p) { print("SEVERE", m, null); }
    public void warning(String m) { print("WARNING", m, null); }
    public void warning(String m, Throwable t) { print("WARNING", m, t); }
    public void warning(String m, Object... p) { print("WARNING", m, null); }
    public void info(String m) { }
    public void info(String m, Throwable t) { }
    public void info(String m, Object... p) { }
    public void fine(String m) { }
    public void fine(String m, Throwable t) { }
    public void fine(String m, Object... p) { }
    public void finer(String m) { }
    public void finer(String m, Throwable t) { }
    public void finer(String m, Object... p) { }
    public void finest(String m) { }
    public void finest(String m, Throwable t) { }
    public void finest(String m, Object... p) { }
    public void enableLogging() { enabled = true; }
    public void disableLogging() { enabled = false; }

    private void print(String level, String m, Throwable t) {
        if (enabled) System.err.println("javafx " + level + ": " + m + (t == null ? "" : " " + t));
    }
}
