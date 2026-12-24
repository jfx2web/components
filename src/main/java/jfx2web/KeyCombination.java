package jfx2web;

/** A key with modifiers, as JavaFX's KeyCombination: for matching events and for a scene's accelerators. */
public abstract class KeyCombination {
    public enum ModifierValue { DOWN, UP, ANY }

    public enum Key { SHIFT, CONTROL, ALT, META, SHORTCUT }

    public record Modifier(Key key, ModifierValue value) { }

    public static final Modifier SHIFT_DOWN = down(Key.SHIFT), CONTROL_DOWN = down(Key.CONTROL), ALT_DOWN = down(Key.ALT),
        META_DOWN = down(Key.META), SHORTCUT_DOWN = down(Key.SHORTCUT);
    public static final Modifier SHIFT_ANY = any(Key.SHIFT), CONTROL_ANY = any(Key.CONTROL), ALT_ANY = any(Key.ALT),
        META_ANY = any(Key.META), SHORTCUT_ANY = any(Key.SHORTCUT);

    private final ModifierValue[] values = {ModifierValue.UP, ModifierValue.UP, ModifierValue.UP, ModifierValue.UP, ModifierValue.UP};

    KeyCombination(Modifier... modifiers) {
        for (var m : modifiers) values[m.key().ordinal()] = m.value();
    }

    private static Modifier down(Key key) { return new Modifier(key, ModifierValue.DOWN); }
    private static Modifier any(Key key) { return new Modifier(key, ModifierValue.ANY); }

    /** {@code "Shortcut+Shift+S"}, or with a quoted character, {@code "Ctrl+'+'"}. */
    public static KeyCombination keyCombination(String text) {
        var quote = text.indexOf('\'');
        var names = (quote < 0 ? text : text.substring(0, quote)).split("\\+");
        var count = quote < 0 ? names.length - 1 : text.substring(0, quote).isEmpty() ? 0 : names.length;
        var modifiers = new Modifier[count];
        for (var i = 0; i < count; i++) {
            var name = names[i].strip();
            modifiers[i] = down(name.equalsIgnoreCase("Ctrl") ? Key.CONTROL : Key.valueOf(name.toUpperCase()));
        }
        if (quote >= 0) return new KeyCharacterCombination(text.substring(quote + 1, text.length() - 1), modifiers);
        var code = KeyCode.getKeyCode(names[count].strip());
        if (code == null) throw new IllegalArgumentException("no such key: " + text);
        return new KeyCodeCombination(code, modifiers);
    }

    public static KeyCombination valueOf(String text) { return keyCombination(text); }

    public boolean match(KeyEvent event) {
        var mac = InputEvent.mac();
        var shortcut = values[Key.SHORTCUT.ordinal()];
        return fits(values[Key.SHIFT.ordinal()], event.isShiftDown()) && fits(values[Key.ALT.ordinal()], event.isAltDown())
            && fits(mac ? values[Key.CONTROL.ordinal()] : join(values[Key.CONTROL.ordinal()], shortcut), event.isControlDown())
            && fits(mac ? join(values[Key.META.ordinal()], shortcut) : values[Key.META.ordinal()], event.isMetaDown());
    }

    private static ModifierValue join(ModifierValue a, ModifierValue b) {
        if (a == ModifierValue.DOWN || b == ModifierValue.DOWN) return ModifierValue.DOWN;
        return a == ModifierValue.ANY || b == ModifierValue.ANY ? ModifierValue.ANY : ModifierValue.UP;
    }

    private static boolean fits(ModifierValue wanted, boolean down) {
        return wanted == ModifierValue.ANY || down == (wanted == ModifierValue.DOWN);
    }

    abstract String keyName();

    public String getName() {
        var names = new String[] {"Shift", "Ctrl", "Alt", "Meta", "Shortcut"};
        var b = new StringBuilder();
        for (var i = 0; i < values.length; i++)
            if (values[i] != ModifierValue.UP) b.append(values[i] == ModifierValue.ANY ? "Ignore " : "").append(names[i]).append('+');
        return b.append(keyName()).toString();
    }

    public String getDisplayText() { return getName(); }

    @Override public boolean equals(Object o) { return o instanceof KeyCombination k && k.getName().equals(getName()); }
    @Override public int hashCode() { return getName().hashCode(); }
    @Override public String toString() { return getName(); }
}
