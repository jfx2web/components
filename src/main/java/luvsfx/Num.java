package luvsfx;

/** Numbers as CSS text, without String.format (200 KB in a TeaVM bundle). */
final class Num {
    private Num() {}

    /** At most six decimals, no trailing zeros. */
    static String of(double v) {
        var n = Math.round(Math.abs(v) * 1_000_000);
        var tail = Long.toString(1_000_000 + n % 1_000_000).substring(1);
        var end = 6;
        while (end > 0 && tail.charAt(end - 1) == '0') end--;
        return (v < 0 && n != 0 ? "-" : "") + n / 1_000_000 + (end == 0 ? "" : "." + tail.substring(0, end));
    }

    static String px(double v) { return v == 0 ? "0" : of(v) + "px"; }
    static String em(double v) { return v == 0 ? "0" : of(v) + "em"; }
}
