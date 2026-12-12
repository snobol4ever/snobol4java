// Assert.java — the xUnit assertions the tests use: Equal NotEqual Null NotNull True False Empty Single Contains
package SNOBOL4.Tests;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
public final class Assert {
    private Assert() { }
    public static final class AssertionFailed extends AssertionError { public AssertionFailed(String m) { super(m); } }
    static Object normal(Object o) { // C#'s Assert.Equal compares sequences element by element
        if (o instanceof Object[] a) return normal(List.of(a));
        if (o instanceof int[] a) { var l = new ArrayList<Object>(); for (var x : a) l.add(x); return l; }
        if (o instanceof long[] a) { var l = new ArrayList<Object>(); for (var x : a) l.add(x); return l; }
        if (o instanceof Collection<?> c && !(o instanceof java.util.Set)) { var l = new ArrayList<Object>(); for (var x : c) l.add(normal(x)); return l; }
        return o;
    }
    static String show(Object o) { return o instanceof String s ? "\"" + s + "\"" : String.valueOf(normal(o)); }
    public static void Equal(Object expected, Object actual) {
        if (!Objects.equals(normal(expected), normal(actual)))
            throw new AssertionFailed("Assert.Equal() Failure\n  Expected: " + show(expected) + "\n  Actual:   " + show(actual));
    }
    public static void Equal(long expected, long actual) { if (expected != actual) throw new AssertionFailed("Assert.Equal() Failure\n  Expected: " + expected + "\n  Actual:   " + actual); }
    public static void Equal(double expected, double actual, double tolerance) { if (Math.abs(expected - actual) > tolerance) throw new AssertionFailed("Assert.Equal() Failure\n  Expected: " + expected + "\n  Actual:   " + actual); }
    public static void NotEqual(Object expected, Object actual) { if (Objects.equals(normal(expected), normal(actual))) throw new AssertionFailed("Assert.NotEqual() Failure: " + show(actual)); }
    public static void Null(Object o) { if (o != null) throw new AssertionFailed("Assert.Null() Failure: " + show(o)); }
    public static void NotNull(Object o) { if (o == null) throw new AssertionFailed("Assert.NotNull() Failure"); }
    public static void True(boolean b) { if (!b) throw new AssertionFailed("Assert.True() Failure"); }
    public static void True(boolean b, String message) { if (!b) throw new AssertionFailed("Assert.True() Failure: " + message); }
    public static void False(boolean b) { if (b) throw new AssertionFailed("Assert.False() Failure"); }
    public static void False(boolean b, String message) { if (b) throw new AssertionFailed("Assert.False() Failure: " + message); }
    public static void Empty(Collection<?> c) { if (!c.isEmpty()) throw new AssertionFailed("Assert.Empty() Failure: " + show(c)); }
    public static void Empty(Map<?, ?> m) { if (!m.isEmpty()) throw new AssertionFailed("Assert.Empty() Failure: " + m); }
    public static void Empty(String s) { if (!s.isEmpty()) throw new AssertionFailed("Assert.Empty() Failure: " + show(s)); }
    public static <T> T Single(Collection<T> c) { if (c.size() != 1) throw new AssertionFailed("Assert.Single() Failure: " + c.size() + " items"); return c.iterator().next(); }
    public static void Contains(Object item, Collection<?> c) { if (!c.contains(item)) throw new AssertionFailed("Assert.Contains() Failure: " + show(item)); }
    public static void Contains(String sub, String s) { if (!s.contains(sub)) throw new AssertionFailed("Assert.Contains() Failure: " + show(sub) + " not in " + show(s)); }
    public static void DoesNotContain(String sub, String s) { if (s.contains(sub)) throw new AssertionFailed("Assert.DoesNotContain() Failure: " + show(sub)); }
}
