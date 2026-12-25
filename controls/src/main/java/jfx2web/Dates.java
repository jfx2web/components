package jfx2web;

import java.time.LocalDate;
import org.teavm.jso.JSBody;

/**
 * Today, names and the typed form of a date, from the browser and its Intl, so that the bundle carries no locale or
 * time zone tables. A date crosses as yyyymmdd.
 */
public final class Dates {
    private Dates() {}

    public static LocalDate today() { return of(todayNumber()); }

    static LocalDate of(int n) { return LocalDate.of(n / 10000, n / 100 % 100, n % 100); }

    public static String format(LocalDate d) { return format(d.getYear(), d.getMonthValue(), d.getDayOfMonth()); }

    /** Null for empty text; an IllegalArgumentException for text that is no date. */
    public static LocalDate parse(String text) {
        if (text.isBlank()) return null;
        var n = parseNumber(text);
        var month = n / 100 % 100;
        var day = n % 100;
        if (n == 0 || month < 1 || month > 12 || day < 1 || day > LocalDate.of(n / 10000, month, 1).lengthOfMonth())
            throw new IllegalArgumentException("not a date: " + text);
        return of(n);
    }

    /** The week of the week-based year, weeks starting on {@code firstDay} (1 Monday) and the first one having at least {@code minimal} days. */
    static int week(LocalDate date, int firstDay, int minimal) {
        var start = date.minusDays((date.getDayOfWeek().getValue() - firstDay + 7) % 7);
        return (start.plusDays(7 - minimal).getDayOfYear() - 1) / 7 + 1;
    }

    @JSBody(script = "var d = new Date(); return d.getFullYear() * 10000 + (d.getMonth() + 1) * 100 + d.getDate();")
    private static native int todayNumber();

    @JSBody(params = {"y", "m", "d"}, script = "var t = new Date(Date.UTC(2000, m - 1, d)); t.setUTCFullYear(y); "
        + "return new Intl.DateTimeFormat(undefined, {year: 'numeric', month: 'numeric', day: 'numeric', calendar: 'gregory', numberingSystem: 'latn', timeZone: 'UTC'}).format(t);")
    private static native String format(int y, int m, int d);

    /** Year first when four digits lead; else in the order the browser writes a date. */
    @JSBody(params = {"text"}, script = "var p = text.match(/\\d+/g); if (!p || p.length !== 3) return 0; var order = ['year', 'month', 'day']; "
        + "if (p[0].length < 3) order = new Intl.DateTimeFormat(undefined, {calendar: 'gregory', timeZone: 'UTC'}).formatToParts(new Date(0))"
        + ".map(function (x) { return x.type; }).filter(function (t) { return order.indexOf(t) >= 0; }); "
        + "var v = {}; order.forEach(function (t, i) { v[t] = +p[i]; }); var y = v.year < 100 ? v.year + 2000 : v.year; "
        + "return y > 9999 || v.month > 99 || v.day > 99 ? 0 : y * 10000 + v.month * 100 + v.day;")
    private static native int parseNumber(String text);

    @JSBody(params = {"m"}, script = "return new Intl.DateTimeFormat(undefined, {month: 'long', calendar: 'gregory', timeZone: 'UTC'}).format(new Date(Date.UTC(2001, m - 1, 1)));")
    static native String monthName(int m);

    /** 1 is Monday: 1 January 2001 was one. */
    @JSBody(params = {"d"}, script = "return new Intl.DateTimeFormat(undefined, {weekday: 'short', timeZone: 'UTC'}).format(new Date(Date.UTC(2001, 0, d)));")
    static native String dayName(int d);

    @JSBody(script = "var l = new Intl.Locale(navigator.language), w = l.getWeekInfo ? l.getWeekInfo() : l.weekInfo; return w ? w.firstDay : 7;")
    static native int firstDayOfWeek();

    @JSBody(script = "var l = new Intl.Locale(navigator.language), w = l.getWeekInfo ? l.getWeekInfo() : l.weekInfo; return w && w.minimalDays ? w.minimalDays : (w && w.firstDay === 1 ? 4 : 1);")
    static native int minimalDays();
}
