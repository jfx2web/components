package jfx2web.start;

import java.util.*;
import org.teavm.model.*;
import org.teavm.model.instructions.*;

/**
 * {@code launch(args)} in a main method says nothing about which application it means: JavaFX looks up the class that calls it.
 * Here the build does: in a class that is an Application the call makes one of it; {@code launch(Main.class, args)} makes one of the class named there.
 */
final class Launches {
    private static final String APPLICATION = "javafx.application.Application";
    private static final MethodReference RUN = new MethodReference("jfx2web.start.Launch", "run", ValueType.object(APPLICATION), ValueType.parse("[Ljava/lang/String;"), ValueType.VOID);

    private Launches() {}

    static void in(ClassHolder type, ClassHierarchy hierarchy) {
        for (var method : type.getMethods()) {
            if (method.getProgram() == null || type.getName().equals(APPLICATION)) continue;
            for (var block : method.getProgram().getBasicBlocks()) for (var at : block) {
                if (!(at instanceof InvokeInstruction call) || call.getInstance() != null || !call.getMethod().getName().equals("launch") || !hierarchy.isSuperType(APPLICATION, call.getMethod().getClassName(), false)) continue;
                var given = call.getArguments();
                var app = given.size() == 1 ? type.getName() : given.size() == 2 && call.getMethod().parameterType(0).isObject(Class.class) ? named(method.getProgram(), given.get(0)) : null;
                if (app == null || !hierarchy.isSuperType(APPLICATION, app, false)) continue;
                var made = method.getProgram().createVariable();
                var create = new ConstructInstruction();
                create.setType(app);
                create.setReceiver(made);
                create.setLocation(call.getLocation());
                var init = new InvokeInstruction();
                init.setType(InvocationType.SPECIAL);
                init.setInstance(made);
                init.setMethod(new MethodReference(app, "<init>", ValueType.VOID));
                init.setLocation(call.getLocation());
                call.insertPreviousAll(List.of(create, init));
                call.setMethod(RUN);
                call.setArguments(made, given.get(given.size() - 1));
            }
        }
    }

    /** The class written there as Main.class. */
    private static String named(Program program, Variable variable) {
        for (var block : program.getBasicBlocks()) for (var one : block)
            if (one instanceof ClassConstantInstruction c && c.getReceiver() == variable && c.getConstant() instanceof ValueType.Object o) return o.getClassName();
        return null;
    }
}
