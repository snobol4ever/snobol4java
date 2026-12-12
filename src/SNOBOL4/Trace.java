// Trace.java — match tracing in the style of Python's logging: logging levels, logger, TRACE, pformat
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
package SNOBOL4;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.stream.Collectors;
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
public class Trace extends Regex {
    Trace() { }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class logging { public static final int DEBUG = 10, INFO = 20, WARNING = 30, ERROR = 40, CRITICAL = 50; }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class logger { // messages use Python %-style placeholders: %r (repr), %s (str), %d (int)
        static int level = logging.ERROR;
        static PrintStream handler = System.err;
        static int _window_size = 24; // size of sliding window display for tracing
        public static void setLevel(int level) { logger.level = level; }
        public static boolean isEnabledFor(int level) { return level >= logger.level; }
        static String window(int size) {
            if (Ϣ().size() > 0) {
                var S = Ϣ(-1);
                var left  = S.subject.substring(Math.max(0, S.pos - size), S.pos);
                var right = S.subject.substring(S.pos, Math.min(S.pos + size, S.subject.length()));
                var pad_left  = " ".repeat(Math.max(0, size - left.length()));
                var pad_right = " ".repeat(Math.max(0, size - right.length()));
                return pformat(pad_left + left) + "|" + String.format("%4d", S.pos) + "|" + pformat(right + pad_right);
            } else return " ".repeat(6 + 2 * size);
        }
        static String format(String msg, Object[] args) {
            var sb = new StringBuilder(); int a = 0;
            for (int i = 0; i < msg.length(); i++) {
                if (msg.charAt(i) != '%' || i + 1 >= msg.length()) { sb.append(msg.charAt(i)); continue; }
                switch (msg.charAt(++i)) {
                    case 'r': sb.append(pformat(args[a++])); break;
                    case 's': case 'd': sb.append(is_function(args[a]) ? pformat(args[a]) : String.valueOf(args[a])); a++; break;
                    default: sb.append(msg.charAt(i)); break;
                }
            }
            return sb.toString();
        }
        static void log(int level, String msg, Object... args) {
            var original_message = format(msg, args);
            handler.println(Ϣ().size() > 0 ? window(_window_size / 2) + " " + original_message : original_message);
        }
        public static void debug(String msg, Object... args)    { if (isEnabledFor(logging.DEBUG))    log(logging.DEBUG, msg, args); }
        public static void info(String msg, Object... args)     { if (isEnabledFor(logging.INFO))     log(logging.INFO, msg, args); }
        public static void warning(String msg, Object... args)  { if (isEnabledFor(logging.WARNING))  log(logging.WARNING, msg, args); }
        public static void error(String msg, Object... args)    { if (isEnabledFor(logging.ERROR))    log(logging.ERROR, msg, args); }
        public static void critical(String msg, Object... args) { if (isEnabledFor(logging.CRITICAL)) log(logging.CRITICAL, msg, args); }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static void TRACE() { TRACE(null, null, null); }
    public static void TRACE(Integer level) { TRACE(level, null, null); }
    public static void TRACE(Integer level, Integer window) { TRACE(level, window, null); }
    public static void TRACE(Integer level, Integer window, PrintStream output) {
        if (window != null)
            logger._window_size = window;
        if (level != null)
            logger.setLevel(level);
        if (output != null)
            logger.handler = output;
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static boolean is_function(Object o) {
        return o instanceof Runnable || o instanceof Supplier || o instanceof Consumer || o instanceof Function
            || o instanceof BiConsumer || o instanceof BooleanSupplier || o instanceof IntSupplier || o instanceof IntConsumer
            || (o != null && o.getClass().isSynthetic());
    }
    static String pformat(Object o) { // Python's pprint.pformat(), approximately
        if (o == null)                  return "None";
        if (o instanceof String s)      return repr(s);
        if (o instanceof Character c)   return repr(c.toString());
        if (o instanceof Memory m)      return repr(m.toString());
        if (o instanceof Boolean b)     return b ? "True" : "False";
        if (is_function(o))             return "<function>";
        return String.valueOf(o);
    }
    static String repr(String s) {
        char q = s.indexOf('\'') >= 0 && s.indexOf('"') < 0 ? '"' : '\'';
        var sb = new StringBuilder().append(q);
        for (char c : s.toCharArray())
            sb.append(switch (c) { case '\\' -> "\\\\"; case '\n' -> "\\n"; case '\r' -> "\\r"; case '\t' -> "\\t"; default -> c == q ? "\\" + q : String.valueOf(c); });
        return sb.append(q).toString();
    }
    static final class joined { // " ".join(pformat(P) for P in AP), formatted only when traced
        final Object[] items;
        joined(Object[] items) { this.items = items; }
        @Override public String toString() { return Arrays.stream(items).map(Trace::pformat).collect(Collectors.joining(" ")); }
    }
    record Memory(String s, int start, int stop) { // C#'s subject.AsMemory(start..stop), sliced only when traced
        @Override public String toString() { return s.substring(start, stop); }
    }
    static Memory AsMemory(String s, int start, int stop) { return new Memory(s, start, stop); }
}
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
