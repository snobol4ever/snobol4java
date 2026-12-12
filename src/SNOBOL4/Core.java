// Core.java — F, Γ, PATTERN, Slice, NULL, SNOBOL (the match frame), Ϣ (the match stack), Generator (yield return)
//
// C#'s "public static partial class S4" is one class spread over nine files.  Java has no partial classes,
// so each file is one class and the files inherit in a chain, Core <- Primitives <- Composition <- Assignment
// <- ShiftReduce <- Regex <- Trace <- Search <- Functions <- S4.  Static methods and nested classes are
// inherited, so "import static SNOBOL4.S4.*" brings in every factory, as "using static SNOBOL4.S4" does.
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
package SNOBOL4;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
public class Core {
    Core() { }
    @SuppressWarnings("serial") public static final class F extends RuntimeException { public F(String message) { super(message, null, false, false); } }
    public static PATTERN Γ(PATTERN P) { return P; } // patterns are immutable, so a copy is the pattern itself
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // Java has no yield return.  A Generator is what the C# compiler makes of a method that yields: a state
    // machine.  advance() switches on state, the resume point after the last yield return, and runs until it
    // yields (yield_return(resume, slice)) or ends (yield_break()).  Locals that live across a yield are fields.
    public static abstract class Generator implements Iterator<Slice>, Iterable<Slice> { // C#'s IEnumerator<Slice>
        protected int state = 0;                                    // 0 at entry, -1 when done
        public Slice Current;
        private boolean peeked = false, has = false;
        protected abstract boolean advance();
        public final boolean MoveNext() { peeked = false; return state >= 0 && advance(); }
        protected final boolean yield_return(int resume, Slice slyce) { state = resume; Current = slyce; return true; }
        protected final boolean yield_break() { state = -1; Current = null; return false; }
        @Override public final boolean hasNext() { if (!peeked) { has = MoveNext(); peeked = true; } return has; }
        @Override public final Slice next() { if (!hasNext()) throw new NoSuchElementException(); peeked = false; return Current; }
        @Override public final Iterator<Slice> iterator() { return this; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // Java has no operator overloading.  Each C# operator is a method named for the pattern it builds:
    //     C#  P + Q    P | Q    P & Q    ~P      P * N      P % N
    //   Java  P.Σ(Q)   P.Π(Q)   P.ρ(Q)   P.π()   P.δ(N)     P.Δ(N)
    // and a String takes part in the pattern algebra wherever an Object is accepted (C#'s implicit operator).
    public static abstract class PATTERN {
        public abstract Generator γ();
        public PATTERN π()                      { return Composition.π(this); }    // pi, unary '~', optional, zero or one
        public PATTERN Σ(Object Q)              { return this instanceof Composition._Σ Σ_ ? new Composition._Σ(append(Σ_.AP, pattern(Q))) : new Composition._Σ(this, pattern(Q)); } // SIGMA, binary +, subsequent
        public PATTERN Π(Object Q)              { return this instanceof Composition._Π Π_ ? new Composition._Π(append(Π_.AP, pattern(Q))) : new Composition._Π(this, pattern(Q)); } // PI, binary |, alternate
        public PATTERN ρ(Object Q)              { return Composition.ρ(this, Q); } // rho, binary &, conjunction
        public PATTERN δ(Consumer<String> N)    { return Assignment.δ(this, N); }  // delta, binary * (Python @), immediate assignment
        public PATTERN Δ(Consumer<String> N)    { return Assignment.Δ(this, N); }  // DELTA, binary %, conditional assignment
        static PATTERN[] append(PATTERN[] AP, PATTERN Q) { var x = java.util.Arrays.copyOf(AP, AP.length + 1); x[AP.length] = Q; return x; }
    }
    public static PATTERN pattern(Object o) { // C#'s implicit operator PATTERN(string s) => σ(s)
        if (o instanceof PATTERN P) return P;
        if (o instanceof String s) return Primitives.σ(s);
        throw new IllegalArgumentException("Not a pattern: " + pformat(o));
    }
    static PATTERN[] patterns(Object[] AP) { var x = new PATTERN[AP.length]; for (int i = 0; i < AP.length; i++) x[i] = pattern(AP[i]); return x; }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class Slice { // Python's slice(start, stop)
        public final int start, stop;
        public Slice(int start, int stop) { this.start = start; this.stop = stop; }
        @Override public String toString() { return "[" + start + ":" + stop + "]"; }
        @Override public boolean equals(Object o) { return o instanceof Slice s && s.start == start && s.stop == stop; }
        @Override public int hashCode() { return 31 * start + stop; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final String NULL = "";
    @SuppressWarnings("unchecked")
    static String str(Object o) { // Python's str(s) or str(s())
        if (o instanceof String s) return s;
        if (o instanceof Supplier<?> f) return String.valueOf(((Supplier<Object>) f).get());
        return String.valueOf(o);
    }
    static int int_(Object o) { // Python's int(n) or int(n())
        if (o instanceof Integer n) return n;
        if (o instanceof IntSupplier f) return f.getAsInt();
        if (o instanceof Supplier<?> f) return ((Number) f.get()).intValue();
        return Integer.parseInt(String.valueOf(o));
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class SNOBOL { // the match frame, one per SEARCH cursor
        public int pos;
        public final String subject;
        public int depth = 0;
        public final List<Runnable> cstack = new ArrayList<>();
        public int itop = -1;
        public final List<Integer> istack = new ArrayList<>();
        public final List<List<Object>> vstack = new ArrayList<>();
        @Override public String toString() { return "('SNOBOL', " + depth + ", " + pos + ", " + subject.length() + ", " + pformat(subject) + ", " + cstack.size() + ")"; }
        public SNOBOL(int pos, String subject) { this.pos = pos; this.subject = subject; }
        public void push(List<Object> lyst) { vstack.add(lyst); }
        public List<Object> pop() { return vstack.remove(vstack.size() - 1); }
        public void shift() { shift("", null); }
        public void shift(String t) { shift(t, null); }
        public void shift(String t, Object v) {
            if (v == null)
                push(new ArrayList<>(List.of(t)));
            else push(new ArrayList<>(List.of(t, v)));
        }
        public void reduce(String t, int n) {
            if (n == 0 && t.equals("Σ"))
                push(new ArrayList<>(List.of("ε")));
            else if (n != 1 || !_transparent.contains(t)) {
                var x = new ArrayList<Object>(List.of(t));
                for (int i = 0; i < n && vstack.size() > 0; i++) // reduces what is there
                    x.add(1, pop());
                push(x);
            }
        }
        static final Set<String> _transparent = Set.of("Σ", "Π", "ρ", "snoExprList", "|", "..");
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final ThreadLocal<List<SNOBOL>> _Ϣ = ThreadLocal.withInitial(ArrayList::new);
    public static List<SNOBOL> Ϣ() { return _Ϣ.get(); } // SNOBOL match stack, one per thread
    public static SNOBOL Ϣ(int i) { var Ϣ = _Ϣ.get(); return Ϣ.get(i < 0 ? Ϣ.size() + i : i); } // Python's Ϣ[i], so Ϣ(-1) is Ϣ[-1]
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static String pformat(Object o) { return Trace.pformat(o); }
}
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
