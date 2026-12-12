// Assignment.java — assignment and evaluation: δ Δ (match), Θ θ (cursor), Λ λ (evaluation)
//
// Python names a variable in the SNOBOL environment ("N"); C# and Java pass a lambda (v -> N = v).
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
package SNOBOL4;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import SNOBOL4.Trace.logger;
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
public class Assignment extends Composition {
    Assignment() { }
    public static PATTERN δ(Object P, Consumer<String> N)   { return new _δ(pattern(P), N); }
    public static PATTERN Δ(Object P, Consumer<String> N)   { return new _Δ(pattern(P), N); }
    public static PATTERN Θ(IntConsumer N)                  { return new _Θ(N); }
    public static PATTERN θ(IntConsumer N)                  { return new _θ(N); }
    public static PATTERN Λ(BooleanSupplier expression)     { return new _Λ(expression); }
    public static PATTERN λ(Runnable command)               { return new _λ(command); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // Immediate match assignment during pattern matching (permanent)
    public static final class _δ extends PATTERN { // delta, binary '*' (Python '@'), SNOBOL4: P $ N
        final PATTERN P; final Consumer<String> N;
        public _δ(PATTERN P, Consumer<String> N) { this.P = P; this.N = N; }
        @Override public String toString() { return "δ(" + pformat(P) + ", " + pformat(N) + ")"; }
        @Override public Generator γ() { return new Generator() {
            Generator _P;
            @Override protected boolean advance() {
                if (state == 0) {
                    logger.debug("δ(%s, %s)", P, N);
                    _P = P.γ();
                }
                while (_P.MoveNext()) {
                    var _1 = _P.Current;
                    var v = Ϣ(-1).subject.substring(_1.start, _1.stop);
                    logger.debug("%s = δ(%r)", N, v);
                    N.accept(v);
                    return yield_return(1, _1);
                }
                return yield_break();
            }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // Conditional match assignment (after successful complete pattern match)
    public static final class _Δ extends PATTERN { // DELTA, binary '%', SNOBOL4: P . N
        final PATTERN P; final Consumer<String> N;
        public _Δ(PATTERN P, Consumer<String> N) { this.P = P; this.N = N; }
        @Override public String toString() { return "Δ(" + pformat(P) + ", " + pformat(N) + ")"; }
        @Override public Generator γ() { return new Generator() {
            Generator _P; Slice _1;
            @Override protected boolean advance() {
                switch (state) {
                    case 0:
                        logger.debug("Δ(%s, %s)", P, N);
                        _P = P.γ();
                        break;
                    case 1:
                        logger.warning("%s = Δ(%r) backtracking...", N, _1);
                        Ϣ(-1).cstack.remove(Ϣ(-1).cstack.size() - 1);
                        break;
                    default: return yield_break();
                }
                while (_P.MoveNext()) {
                    var _1 = this._1 = _P.Current;
                    logger.info("%s = Δ(%r) SUCCESS", N, _1);
                    var subject = Ϣ(-1).subject;
                    Ϣ(-1).cstack.add(() -> N.accept(subject.substring(_1.start, _1.stop)));
                    return yield_return(1, _1);
                }
                return yield_break();
            }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // Immediate cursor assignment during pattern matching
    public static final class _Θ extends PATTERN {
        final IntConsumer N;
        public _Θ(IntConsumer N) { this.N = N; }
        @Override public String toString() { return "Θ(" + pformat(N) + ")"; }
        @Override public Generator γ() { return new Generator() {
            @Override protected boolean advance() { switch (state) {
                case 0:
                    logger.info("Θ(%s) SUCCESS", N);
                    N.accept(Ϣ(-1).pos);
                    return yield_return(1, new Slice(Ϣ(-1).pos, Ϣ(-1).pos));
                case 1:
                    logger.warning("Θ(%s) backtracking...", N);
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // Conditional cursor assignment (after successful complete pattern match)
    public static final class _θ extends PATTERN {
        final IntConsumer N;
        public _θ(IntConsumer N) { this.N = N; }
        @Override public String toString() { return "θ(" + pformat(N) + ")"; }
        @Override public Generator γ() { return new Generator() {
            @Override protected boolean advance() { switch (state) {
                case 0:
                    logger.info("θ(%s) SUCCESS", N);
                    int pos = Ϣ(-1).pos;
                    Ϣ(-1).cstack.add(() -> N.accept(pos));
                    return yield_return(1, new Slice(Ϣ(-1).pos, Ϣ(-1).pos));
                case 1:
                    logger.warning("θ(%s) backtracking...", N);
                    Ϣ(-1).cstack.remove(Ϣ(-1).cstack.size() - 1);
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // Immediate evaluation as test during pattern matching
    public static final class _Λ extends PATTERN { // lambda, P *eval(), *EQ(), *IDENT(), P $ tx $ *func(tx)
        final BooleanSupplier expression;
        public _Λ(BooleanSupplier expression) { this.expression = expression; }
        @Override public String toString() { return "Λ(" + pformat(expression) + ")"; }
        @Override public Generator γ() { return new Generator() {
            @Override protected boolean advance() { switch (state) {
                case 0:
                    logger.debug("Λ(function) evaluating...");
                    boolean success = false;
                    try { success = expression.getAsBoolean(); }
                    catch (Exception e) { logger.error("Λ(function) EXCEPTION evaluating. (%r) FAIL!", e.getMessage()); return yield_break(); }
                    if (success) {
                        logger.info("Λ(function) SUCCESS");
                        return yield_return(1, new Slice(Ϣ(-1).pos, Ϣ(-1).pos));
                    } else logger.warning("Λ(function) FAIL!");
                    return yield_break();
                case 1:
                    logger.warning("Λ(function) backtracking...");
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // Conditional match execution (after successful complete pattern match)
    public static final class _λ extends PATTERN { // LAMBDA, P . *exec(), P . tx . *func(tx)
        final Runnable command;
        public _λ(Runnable command) { this.command = command; }
        @Override public String toString() { return "λ(" + pformat(command) + ")"; }
        @Override public Generator γ() { return new Generator() {
            @Override protected boolean advance() { switch (state) {
                case 0:
                    logger.debug("λ(function) compiling...");
                    if (command != null) {
                        logger.info("λ(function) SUCCESS");
                        Ϣ(-1).cstack.add(command);
                        return yield_return(1, new Slice(Ϣ(-1).pos, Ϣ(-1).pos));
                    } else return yield_return(2, new Slice(Ϣ(-1).pos, Ϣ(-1).pos));
                case 1:
                    logger.warning("λ(function) backtracking...");
                    Ϣ(-1).cstack.remove(Ϣ(-1).cstack.size() - 1);
                    return yield_break();
            } return yield_break(); }
        }; }
    }
}
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
