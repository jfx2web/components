package jfx2web;

/** JavaFX's key codes, found from the browser's keyCode, which follows the keyboard layout as JavaFX does. */
public enum KeyCode {
    ENTER(13, "Enter"), BACK_SPACE(8, "Backspace"), TAB(9, "Tab"), CANCEL(3, "Cancel"), CLEAR(12, "Clear"), SHIFT(16, "Shift"),
    CONTROL(17, "Ctrl"), ALT(18, "Alt"), PAUSE(19, "Pause"), CAPS(20, "Caps Lock"), ESCAPE(27, "Esc"), SPACE(32, "Space"),
    PAGE_UP(33, "Page Up"), PAGE_DOWN(34, "Page Down"), END(35, "End"), HOME(36, "Home"), LEFT(37, "Left"), UP(38, "Up"),
    RIGHT(39, "Right"), DOWN(40, "Down"), PRINTSCREEN(44, "Print Screen"), INSERT(45, "Insert"), DELETE(46, "Delete"), HELP(47, "Help"),
    DIGIT0(48, "0"), DIGIT1(49, "1"), DIGIT2(50, "2"), DIGIT3(51, "3"), DIGIT4(52, "4"), DIGIT5(53, "5"), DIGIT6(54, "6"),
    DIGIT7(55, "7"), DIGIT8(56, "8"), DIGIT9(57, "9"),
    A(65, "A"), B(66, "B"), C(67, "C"), D(68, "D"), E(69, "E"), F(70, "F"), G(71, "G"), H(72, "H"), I(73, "I"), J(74, "J"),
    K(75, "K"), L(76, "L"), M(77, "M"), N(78, "N"), O(79, "O"), P(80, "P"), Q(81, "Q"), R(82, "R"), S(83, "S"), T(84, "T"),
    U(85, "U"), V(86, "V"), W(87, "W"), X(88, "X"), Y(89, "Y"), Z(90, "Z"),
    WINDOWS(91, "Windows"), CONTEXT_MENU(93, "Context Menu"),
    NUMPAD0(96, "Numpad 0"), NUMPAD1(97, "Numpad 1"), NUMPAD2(98, "Numpad 2"), NUMPAD3(99, "Numpad 3"), NUMPAD4(100, "Numpad 4"),
    NUMPAD5(101, "Numpad 5"), NUMPAD6(102, "Numpad 6"), NUMPAD7(103, "Numpad 7"), NUMPAD8(104, "Numpad 8"), NUMPAD9(105, "Numpad 9"),
    MULTIPLY(106, "Multiply"), ADD(107, "Add"), SEPARATOR(108, "Separator"), SUBTRACT(109, "Subtract"), DECIMAL(110, "Decimal"), DIVIDE(111, "Divide"),
    F1(112, "F1"), F2(113, "F2"), F3(114, "F3"), F4(115, "F4"), F5(116, "F5"), F6(117, "F6"), F7(118, "F7"), F8(119, "F8"),
    F9(120, "F9"), F10(121, "F10"), F11(122, "F11"), F12(123, "F12"),
    NUM_LOCK(144, "Num Lock"), SCROLL_LOCK(145, "Scroll Lock"),
    SEMICOLON(186, "Semicolon"), EQUALS(187, "Equals"), COMMA(188, "Comma"), MINUS(189, "Minus"), PERIOD(190, "Period"), SLASH(191, "Slash"),
    BACK_QUOTE(192, "Back Quote"), OPEN_BRACKET(219, "Open Bracket"), BACK_SLASH(220, "Back Slash"), CLOSE_BRACKET(221, "Close Bracket"),
    QUOTE(222, "Quote"), META(224, "Meta"), POWER(0x199, "Power"), TRACK_PREV(177, "Previous Track"), TRACK_NEXT(176, "Next Track"), PLAY(179, "Play"),
    STOP(178, "Stop"), MUTE(173, "Mute"), VOLUME_DOWN(174, "Volume Down"), VOLUME_UP(175, "Volume Up"), ALT_GRAPH(225, "Alt Graph"), UNDEFINED(0, "Undefined");

    final int code;
    private final String name;

    KeyCode(int code, String name) {
        this.code = code;
        this.name = name;
    }

    static KeyCode fromBrowser(int code) {
        // Firefox numbers three punctuation keys its own way
        var c = code == 59 ? 186 : code == 61 ? 187 : code == 173 ? 189 : code;
        for (var k : values()) if (k.code == c) return k;
        return UNDEFINED;
    }

    public static KeyCode getKeyCode(String name) {
        for (var k : values()) if (k.name.equalsIgnoreCase(name) || k.name().equalsIgnoreCase(name)) return k;
        return null;
    }

    public String getName() { return name; }
    public int getCode() { return code; }
    public boolean isLetterKey() { return code >= A.code && code <= Z.code; }
    public boolean isDigitKey() { return code >= DIGIT0.code && code <= DIGIT9.code || isKeypadKey() && code <= NUMPAD9.code; }
    public boolean isKeypadKey() { return code >= NUMPAD0.code && code <= DIVIDE.code; }
    public boolean isFunctionKey() { return code >= F1.code && code <= F12.code; }
    public boolean isArrowKey() { return code >= LEFT.code && code <= DOWN.code; }
    public boolean isNavigationKey() { return code >= PAGE_UP.code && code <= DOWN.code; }
    public boolean isWhitespaceKey() { return this == ENTER || this == TAB || this == SPACE; }
    public boolean isModifierKey() { return this == SHIFT || this == CONTROL || this == ALT || this == META || this == ALT_GRAPH || this == WINDOWS; }
}
