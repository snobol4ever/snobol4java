// TestRunner.java — runs every @Fact and every @InlineData of every @Theory in the Tests_* classes, xUnit style.
// Usage: java SNOBOL4.Tests.TestRunner [Tests_X ...] [-v]   (run in the directory holding the test data files)
package SNOBOL4.Tests;
import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
public final class TestRunner {
    static int passed = 0, failed = 0;
    static boolean verbose = false;
    static Object convert(String s, Class<?> t) {
        if (t == String.class) return s.equals("null") ? null : s;
        if (t == int.class || t == Integer.class) return Integer.parseInt(s);
        if (t == long.class || t == Long.class) return Long.parseLong(s);
        if (t == boolean.class || t == Boolean.class) return Boolean.parseBoolean(s);
        if (t == double.class || t == Double.class) return Double.parseDouble(s);
        if (t == char.class || t == Character.class) return s.charAt(0);
        throw new IllegalArgumentException("InlineData cannot convert to " + t);
    }
    static void run(Class<?> c, Method m, String[] data) {
        String name = c.getSimpleName() + "." + m.getName() + (data == null ? "" : "(" + String.join(", ", Arrays.stream(data).map(d -> "\"" + d + "\"").toList()) + ")");
        try {
            Object[] args = new Object[m.getParameterCount()];
            if (data != null) {
                if (data.length != args.length) throw new IllegalArgumentException("InlineData has " + data.length + " values for " + args.length + " parameters");
                for (int i = 0; i < args.length; i++) args[i] = convert(data[i], m.getParameterTypes()[i]);
            }
            Object instance = Modifier.isStatic(m.getModifiers()) ? null : c.getDeclaredConstructor().newInstance();
            m.setAccessible(true);
            m.invoke(instance, args);
            passed++;
            if (verbose) System.out.println("  Passed " + name);
        } catch (Throwable e) {
            Throwable cause = e instanceof InvocationTargetException ite ? ite.getCause() : e;
            if (cause instanceof ExceptionInInitializerError eie && eie.getCause() != null) cause = eie.getCause();
            failed++;
            System.out.println("  Failed " + name);
            System.out.println("    " + String.valueOf(cause).replace("\n", "\n    "));
            if (!(cause instanceof AssertionError))
                for (var f : Arrays.copyOf(cause.getStackTrace(), Math.min(8, cause.getStackTrace().length))) System.out.println("      at " + f);
        }
    }
    public static void main(String[] argv) throws Exception {
        List<String> names = new ArrayList<>();
        for (var a : argv) if (a.equals("-v")) verbose = true; else names.add(a);
        if (names.isEmpty()) { // discover Tests_*.class beside this class
            var dir = new File(TestRunner.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toPath().resolve("SNOBOL4/Tests").toFile();
            for (var f : dir.listFiles()) { var n = f.getName(); if (n.startsWith("Tests_") && n.endsWith(".class") && !n.contains("$")) names.add(n.substring(0, n.length() - 6)); }
            names.sort(Comparator.naturalOrder());
        }
        long t0 = System.nanoTime();
        for (var n : names) {
            Class<?> c = Class.forName("SNOBOL4.Tests." + n);
            var methods = new ArrayList<>(Arrays.asList(c.getDeclaredMethods()));
            methods.sort(Comparator.comparing(Method::getName));
            int before = passed + failed;
            for (var m : methods) {
                if (m.isAnnotationPresent(Fact.class)) run(c, m, null);
                else if (m.isAnnotationPresent(Theory.class))
                    for (var d : m.getAnnotationsByType(InlineData.class)) run(c, m, d.value());
            }
            if (verbose || passed + failed == before) System.out.println(n + ": " + (passed + failed - before) + " tests");
        }
        double secs = (System.nanoTime() - t0) / 1e9;
        System.out.printf("%s  - Failed: %5d, Passed: %5d, Skipped: %5d, Total: %5d, Duration: %.1f s%n", failed == 0 ? "Passed!" : "Failed!", failed, passed, 0, passed + failed, secs);
        System.exit(failed == 0 ? 0 : 1);
    }
}
