// ShiftReduce.java — shift-reduce parser support: nPush nInc nPop (counter stack), Shift Reduce Pop (value stack)
//
// Every action is queued on Ϣ(-1).cstack and runs only after the whole match succeeds.
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
package SNOBOL4;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import SNOBOL4.Trace.logger;
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
public class ShiftReduce extends Assignment {
    ShiftReduce() { }
    public static PATTERN nPush()                                       { return new _nPush(); }
    public static PATTERN nInc()                                        { return new _nInc(); }
    public static PATTERN nPop()                                        { return new _nPop(); }
    public static PATTERN Shift()                                       { return new _Shift(null, null); }
    public static PATTERN Shift(String t)                               { return new _Shift(t, null); }
    public static PATTERN Shift(String t, Supplier<Object> v)           { return new _Shift(t, v); }
    public static PATTERN Reduce(String t)                              { return new _Reduce(t, -1); }
    public static PATTERN Reduce(String t, int x)                       { return new _Reduce(t, x); }
    public static PATTERN Reduce(Supplier<Object> t)                    { return new _Reduce(t, -1); }
    public static PATTERN Reduce(Supplier<Object> t, int x)             { return new _Reduce(t, x); }
    public static PATTERN Reduce(String t, Function<Integer, Integer> x){ return new _Reduce(t, x); }
    public static PATTERN Pop(Consumer<List<Object>> v)                 { return new _Pop(v); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static void pop(List<Runnable> cstack) { cstack.remove(cstack.size() - 1); } // Python's list.pop()
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _nPush extends PATTERN {
        @Override public String toString() { return "nPush()"; }
        @Override public Generator γ() { return new Generator() {
            @Override protected boolean advance() { switch (state) {
                case 0:
                    logger.info("nPush() SUCCESS");
                    Ϣ(-1).cstack.add(() -> Ϣ(-1).itop += 1);
                    Ϣ(-1).cstack.add(() -> Ϣ(-1).istack.add(0));
                    return yield_return(1, new Slice(Ϣ(-1).pos, Ϣ(-1).pos));
                case 1:
                    logger.warning("nPush() backtracking...");
                    pop(Ϣ(-1).cstack);
                    pop(Ϣ(-1).cstack);
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _nInc extends PATTERN {
        @Override public String toString() { return "nInc()"; }
        @Override public Generator γ() { return new Generator() {
            @Override protected boolean advance() { switch (state) {
                case 0:
                    logger.info("nInc() SUCCESS");
                    Ϣ(-1).cstack.add(() -> Ϣ(-1).istack.set(Ϣ(-1).itop, Ϣ(-1).istack.get(Ϣ(-1).itop) + 1));
                    return yield_return(1, new Slice(Ϣ(-1).pos, Ϣ(-1).pos));
                case 1:
                    logger.warning("nInc() backtracking...");
                    pop(Ϣ(-1).cstack);
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _nPop extends PATTERN {
        @Override public String toString() { return "nPop()"; }
        @Override public Generator γ() { return new Generator() {
            @Override protected boolean advance() { switch (state) {
                case 0:
                    logger.info("nPop() SUCCESS");
                    Ϣ(-1).cstack.add(() -> Ϣ(-1).istack.remove(Ϣ(-1).istack.size() - 1));
                    Ϣ(-1).cstack.add(() -> Ϣ(-1).itop -= 1);
                    return yield_return(1, new Slice(Ϣ(-1).pos, Ϣ(-1).pos));
                case 1:
                    logger.warning("nPop() backtracking...");
                    pop(Ϣ(-1).cstack);
                    pop(Ϣ(-1).cstack);
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _Shift extends PATTERN {
        final String t; final Supplier<Object> v;
        public _Shift(String t, Supplier<Object> v) { this.t = t; this.v = v; }
        @Override public String toString() { return "Shift(" + pformat(t) + ", " + pformat(v) + ")"; }
        @Override public Generator γ() { return new Generator() {
            @Override protected boolean advance() { switch (state) {
                case 0:
                    logger.info("Shift(%r, %r) SUCCESS", t, v);
                    if (t == null)      Ϣ(-1).cstack.add(() -> Ϣ(-1).shift());
                    else if (v == null) Ϣ(-1).cstack.add(() -> Ϣ(-1).shift(t));
                    else                Ϣ(-1).cstack.add(() -> Ϣ(-1).shift(t, v.get()));
                    return yield_return(1, new Slice(Ϣ(-1).pos, Ϣ(-1).pos));
                case 1:
                    logger.warning("Shift(%r, %r) backtracking...", t, v);
                    pop(Ϣ(-1).cstack);
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // t is a tag string, or a Supplier<Object> evaluated when the action runs.
    // x is a child count: -1 = istack[itop], -2 = istack[itop + 1], or a Function<Integer, Integer> of istack[itop] (null = no reduction).
    public static final class _Reduce extends PATTERN {
        final Object t; final Object x;
        public _Reduce(Object t, Object x) { this.t = t; this.x = x; }
        @Override public String toString() { return "Reduce(" + pformat(t) + ", " + pformat(x) + ")"; }
        @SuppressWarnings("unchecked")
        void action() {
            Object tv = this.t instanceof Supplier<?> f ? f.get() : this.t;
            var t = tv == null ? "" : tv.toString();
            int top = Ϣ(-1).itop >= 0 ? Ϣ(-1).istack.get(Ϣ(-1).itop) : 0;
            Integer x;
            if (this.x instanceof Integer n)
                x = n == -2 ? Ϣ(-1).istack.get(Ϣ(-1).itop + 1)
                  : n == -1 ? top
                  : n;
            else if (this.x instanceof Function<?, ?> nf)
                x = ((Function<Integer, Integer>) nf).apply(top);
            else throw new IllegalArgumentException("Reduce(" + pformat(this.x) + ")");
            if (x != null) Ϣ(-1).reduce(t, x);
        }
        @Override public Generator γ() { return new Generator() {
            @Override protected boolean advance() { switch (state) {
                case 0:
                    logger.info("Reduce(%r, %r) SUCCESS", t, x);
                    Ϣ(-1).cstack.add(_Reduce.this::action);
                    return yield_return(1, new Slice(Ϣ(-1).pos, Ϣ(-1).pos));
                case 1:
                    logger.warning("Reduce(%r, %r) backtracking...", t, x);
                    pop(Ϣ(-1).cstack);
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _Pop extends PATTERN {
        final Consumer<List<Object>> v;
        public _Pop(Consumer<List<Object>> v) { this.v = v; }
        @Override public String toString() { return "Pop(" + pformat(v) + ")"; }
        @Override public Generator γ() { return new Generator() {
            @Override protected boolean advance() { switch (state) {
                case 0:
                    logger.info("Pop(%s) SUCCESS", v);
                    Ϣ(-1).cstack.add(() -> v.accept(Ϣ(-1).pop()));
                    return yield_return(1, new Slice(Ϣ(-1).pos, Ϣ(-1).pos));
                case 1:
                    logger.warning("Pop(%s) backtracking...", v);
                    pop(Ϣ(-1).cstack);
                    return yield_break();
            } return yield_break(); }
        }; }
    }
}
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
