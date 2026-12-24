package luvsfx;

/** A linear gradient: a direction ("to bottom"), or a length from the top ("5px") after which the last colour stays. */
record Gradient(String to, Stop... stops) implements Paint {
    @Override public boolean gradient() { return true; }

    @Override public String fx() {
        return "linear-gradient(" + (to.startsWith("to ") ? to : "from 0px 0px to 0px " + to) + list(null) + ")";
    }

    @Override public String web(Palette p) { return "linear-gradient(" + (to.startsWith("to ") ? to : "to bottom") + list(p) + ")"; }

    private String list(Palette p) {
        var b = new StringBuilder();
        for (var i = 0; i < stops.length; i++) {
            var s = stops[i];
            b.append(", ").append(p == null ? s.paint().fx() : s.paint().web(p));
            if (s.at() >= 0) b.append(' ').append(Num.of(s.at() * 100)).append('%');
            else if (p != null && !to.startsWith("to ")) b.append(i == 0 ? " 0" : " " + to);
        }
        return b.toString();
    }
}
