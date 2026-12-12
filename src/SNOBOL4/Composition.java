// Composition.java — composite patterns: Σ (sequence), Π (alternation), ρ (conjunction), π (optional), ARBNO, MARBNO, ζ (deferred)
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
package SNOBOL4;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import SNOBOL4.Trace.logger;
import SNOBOL4.Trace.joined;
import static SNOBOL4.Trace.AsMemory;
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
public class Composition extends Primitives {
    Composition() { }
    public static PATTERN Σ(Object... AP)               { return new _Σ(patterns(AP)); }
    public static PATTERN Π(Object... AP)               { return new _Π(patterns(AP)); }
    public static PATTERN ρ(Object P, Object Q)         { return new _ρ(pattern(P), pattern(Q)); }
    public static PATTERN π(Object P)                   { return new _π(pattern(P)); }
    public static PATTERN ARBNO(Object P)               { return new _ARBNO(pattern(P)); }
    public static PATTERN MARBNO(Object P)              { return new _MARBNO(pattern(P)); }
    public static PATTERN ζ(Supplier<PATTERN> N)        { return new _ζ(N); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _Σ extends PATTERN { // SIGMA, Σ, sequence, subsequents, SNOBOL4: P Q R S T ...
        final PATTERN[] AP;
        public _Σ(PATTERN... AP) { this.AP = AP; }
        @Override public String toString() { return "Σ(*" + AP.length + ")"; }
        @Override public Generator γ() { return new Generator() {
            int pos0, cursor; Generator[] Ag;
            @Override protected Step body() {
                Ϣ(-1).depth += 1; pos0 = Ϣ(-1).pos;
                Ag = new Generator[AP.length];
                logger.debug("Σ(%s) trying(%d)...", new joined(AP), pos0);
                cursor = 0;
                return loop();
            }
            Step loop() {
                while (cursor >= 0) {
                    if (cursor >= AP.length) {
                        logger.info("Σ(*) SUCCESS(%d,%d)=%s", pos0, Ϣ(-1).pos - pos0, AsMemory(Ϣ(-1).subject, pos0, Ϣ(-1).pos));
                        return yield_return(new Slice(pos0, Ϣ(-1).pos), () -> {
                            logger.warning("Σ(*) backtracking(%d,%d)...", pos0, Ϣ(-1).pos);
                            cursor -= 1;
                            return loop();
                        });
                    }
                    if (Ag[cursor] == null) Ag[cursor] = AP[cursor].γ();
                    if (Ag[cursor].MoveNext())
                        cursor += 1;
                    else {
                        Ag[cursor] = null;
                        cursor -= 1;
                    }
                }
                Ϣ(-1).depth -= 1;
                return yield_break();
            }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _Π extends PATTERN { // PI, Π, possibilities, alternates, alternatives, SNOBOL4: P | Q | R | S | ...
        final PATTERN[] AP;
        public _Π(PATTERN... AP) { this.AP = AP; }
        @Override public String toString() { return "Π(*" + AP.length + ")"; }
        @Override public Generator γ() { return new Generator() { @Override protected Step body() {
            logger.debug("Π(%s) trying(%d)...", new joined(AP), Ϣ(-1).pos);
            Ϣ(-1).depth += 1;
            return each(0);
        }
        Step each(int i) { // foreach (var P in AP) foreach (var _1 in P.γ()) yield return _1;
            if (i < AP.length) return yield_from(AP[i].γ(), () -> each(i + 1));
            Ϣ(-1).depth -= 1;
            return yield_break();
        } }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _ρ extends PATTERN { // rho, AND, conjunction
        final PATTERN P, Q;
        public _ρ(PATTERN P, PATTERN Q) { this.P = P; this.Q = Q; }
        @Override public String toString() { return "ρ(*2)"; }
        @Override public Generator γ() { return new Generator() {
            int pos0; Generator _P;
            @Override protected Step body() { Ϣ(-1).depth += 1; pos0 = Ϣ(-1).pos; _P = P.γ(); return loop(); }
            Step loop() {
                while (_P.MoveNext()) {
                    var _1 = _P.Current;
                    int pos1 = Ϣ(-1).pos;
                    Ϣ(-1).pos = pos0;
                    if (Q.γ().MoveNext()) {
                        if (Ϣ(-1).pos == pos1)
                            return yield_return(_1, () -> {
                                Ϣ(-1).pos = pos0;
                                return loop();
                            });
                    } else Ϣ(-1).pos = pos0;
                }
                Ϣ(-1).depth -= 1;
                return yield_break();
            }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _π extends PATTERN { // pi, π, optional, SNOBOL4: P | epsilon
        final PATTERN P;
        public _π(PATTERN P) { this.P = P; }
        @Override public String toString() { return "π(" + pformat(P) + ")"; }
        @Override public Generator γ() { return new Generator() { @Override protected Step body() {
            Ϣ(-1).depth += 1;
            return yield_from(P.γ(), () ->
                   yield_return(new Slice(Ϣ(-1).pos, Ϣ(-1).pos), () -> {
                       Ϣ(-1).depth -= 1;
                       return yield_break();
                   }));
        } }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static class _ARBNO extends PATTERN {
        final PATTERN P;
        public _ARBNO(PATTERN P) { this.P = P; }
        @Override public String toString() { return "ARBNO(" + pformat(P) + ")"; }
        @Override public Generator γ() { return new Generator() {
            int pos0, cursor; List<Generator> Ag;
            @Override protected Step body() {
                Ϣ(-1).depth += 1; pos0 = Ϣ(-1).pos;
                logger.debug("ARBNO(%s) trying(%d)...", P, pos0);
                cursor = 0;
                Ag = new ArrayList<>();
                return loop();
            }
            Step loop() {
                while (cursor >= 0) {
                    if (cursor >= Ag.size()) {
                        logger.info("ARBNO(%s) SUCCESS(%d,%d)=%s", P, pos0, Ϣ(-1).pos - pos0, AsMemory(Ϣ(-1).subject, pos0, Ϣ(-1).pos));
                        return yield_return(new Slice(pos0, Ϣ(-1).pos), () -> {
                            logger.warning("ARBNO(%s) backtracking(%d)...", P, pos0);
                            step();
                            return loop();
                        });
                    }
                    step();
                }
                Ϣ(-1).depth -= 1;
                return yield_break();
            }
            void step() { // the rest of the loop body, after the yield
                if (cursor >= Ag.size())
                    Ag.add(P.γ());
                if (Ag.get(cursor).MoveNext())
                    cursor += 1;
                else {
                    cursor -= 1;
                    Ag.remove(Ag.size() - 1);
                }
            }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _MARBNO extends _ARBNO { public _MARBNO(PATTERN P) { super(P); } }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _ζ extends PATTERN { // zeta, deferred pattern, SNOBOL4: *P
        final Supplier<PATTERN> N;
        public _ζ(Supplier<PATTERN> N) { this.N = N; }
        @Override public String toString() { return "ζ(" + pformat(N) + ")"; }
        @Override public Generator γ() { return new Generator() { @Override protected Step body() {
            var P = N.get();
            return yield_from(P.γ());
        } }; }
    }
}
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
