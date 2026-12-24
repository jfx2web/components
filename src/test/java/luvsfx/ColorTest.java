package luvsfx;

import static org.junit.jupiter.api.Assertions.*;

import com.sun.javafx.util.Utils;
import java.util.Random;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.Test;

/** Our colour arithmetic against JavaFX's own classes. */
class ColorTest {
    static Rgba ours(Color c) { return new Rgba(c.getRed(), c.getGreen(), c.getBlue(), c.getOpacity()); }

    static void same(Color want, Rgba got, String what) {
        var off = Math.max(Math.abs(want.getRed() - got.r()), Math.max(Math.abs(want.getGreen() - got.g()), Math.max(Math.abs(want.getBlue() - got.b()), Math.abs(want.getOpacity() - got.a()))));
        assertTrue(off < 1e-5, () -> what + ": JavaFX " + want + ", ours " + got);
    }

    @Test void deriveIsJavaFx() {
        var random = new Random(7);
        for (var i = 0; i < 20_000; i++) {
            var c = i % 5 == 0 ? Color.gray(random.nextDouble()) : Color.rgb(random.nextInt(256), random.nextInt(256), random.nextInt(256));
            var by = random.nextDouble() * 2 - 1;
            same(Utils.deriveColor(c, by), ours(c).derive(by), "derive(" + c + ", " + by + ")");
        }
    }

    @Test void ladderIsJavaFx() {
        var random = new Random(8);
        for (var i = 0; i < 5_000; i++) {
            var c = Color.rgb(random.nextInt(256), random.nextInt(256), random.nextInt(256));
            var stops = new javafx.scene.paint.Stop[] {new javafx.scene.paint.Stop(0.2, Color.RED), new javafx.scene.paint.Stop(0.5, Color.WHITE), new javafx.scene.paint.Stop(0.9, Color.NAVY)};
            same(Utils.ladder(c, stops), ours(c).ladder(new Step(ours(Color.RED), 0.2), new Step(ours(Color.WHITE), 0.5), new Step(ours(Color.NAVY), 0.9)), "ladder(" + c + ")");
        }
    }
}
