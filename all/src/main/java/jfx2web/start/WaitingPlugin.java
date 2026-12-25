package jfx2web.start;

import java.util.List;
import org.teavm.backend.javascript.TeaVMJavaScriptHost;
import org.teavm.dependency.DependencyPlugin;
import org.teavm.model.MethodReference;
import org.teavm.model.ValueType;
import org.teavm.vm.spi.TeaVMHost;

/** An app that reaches a showAndWait gets the page ready for it at its start; any other page carries nothing of it. */
final class WaitingPlugin {
    private static final MethodReference PREPARE = new MethodReference("jfx2web.Waiting", "prepare", ValueType.VOID), ALLOW = new MethodReference("jfx2web.Waiting", "allow", ValueType.VOID);

    private WaitingPlugin() {}

    static void install(TeaVMHost host, TeaVMJavaScriptHost script) {
        for (var waits : List.of(new MethodReference("javafx.scene.control.Dialog", "showAndWait", ValueType.object("java.util.Optional")), new MethodReference("javafx.stage.Stage", "showAndWait", ValueType.VOID)))
            host.add(waits, (DependencyPlugin) (agent, method) -> agent.linkMethod(ALLOW).use());
        script.add(PREPARE, (context, writer, method) -> {
            var allow = context.getDependency().getMethod(ALLOW);
            if (allow != null && allow.isUsed()) writer.appendMethod(ALLOW).append("();").softNewLine();
        });
    }
}
