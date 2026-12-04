package nextech.gui;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Reaches the existing nextech.dlc.Nextech state without its source.
 * Names and types come from the class file of nextechdlc-1_0.jar:
 *   private static boolean enabled
 *   private static void sendNotification(boolean)
 * If either is missing or has another shape, the bridge reports unavailable and the GUI says why.
 */
public final class NextechBridge {

    private static final String TARGET_CLASS = "nextech.dlc.Nextech";

    private static boolean resolved;
    private static Field enabledField;
    private static Method notifyMethod;
    private static String error;

    private NextechBridge() {
    }

    private static synchronized void resolve() {
        if (resolved) {
            return;
        }
        resolved = true;
        try {
            Class<?> c = Class.forName(TARGET_CLASS);

            Field f = c.getDeclaredField("enabled");
            if (f.getType() != boolean.class || !Modifier.isStatic(f.getModifiers())) {
                throw new NoSuchFieldException("'enabled' is not a static boolean");
            }
            f.setAccessible(true);

            Method m = c.getDeclaredMethod("sendNotification", boolean.class);
            if (!Modifier.isStatic(m.getModifiers())) {
                throw new NoSuchMethodException("'sendNotification' is not static");
            }
            m.setAccessible(true);

            enabledField = f;
            notifyMethod = m;
        } catch (ReflectiveOperationException | RuntimeException e) {
            error = e.toString();
        }
    }

    public static boolean available() {
        resolve();
        return error == null;
    }

    public static String error() {
        resolve();
        return error;
    }

    public static boolean isEnabled() {
        resolve();
        if (error != null) {
            return false;
        }
        try {
            return enabledField.getBoolean(null);
        } catch (IllegalAccessException e) {
            error = e.toString();
            return false;
        }
    }

    public static void setEnabled(boolean value) {
        resolve();
        if (error != null) {
            return;
        }
        try {
            enabledField.setBoolean(null, value);
            notifyMethod.invoke(null, value);
        } catch (ReflectiveOperationException e) {
            error = e.toString();
        }
    }
}
