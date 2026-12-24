package jfx2web.emul;

import org.teavm.extension.spi.substitution.SimpleSubstitutionPolicy;
import org.teavm.extension.spi.substitution.SubstitutionSink;

/** javafx.base runs in the browser unchanged except its logger, which needs System.Logger (absent in TeaVM): swapped for a stand-in. */
public class JavaFxSubstitution extends SimpleSubstitutionPolicy {
    @Override
    public void contribute(SubstitutionSink sink) {
        sink.substitutePackage("com.sun.javafx.logging", "jfx2web.emul.logging");
    }
}
