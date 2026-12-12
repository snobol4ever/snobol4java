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
            @Override protected boolean advance() {
                switch (state) {
                    case 0:
                        Ϣ(-1).depth += 1; pos0 = Ϣ(-1).pos;
                        Ag = new Generator[AP.length];
                        logger.debug("Σ(%s) trying(%d)...", new joined(AP), pos0);
                        cursor = 0;
                        break;
                    case 1:
                        logger.warning("Σ(*) backtracking(%d,%d)...", pos0, Ϣ(-1).pos);
                        cursor -= 1;
                        break;
                    default: return yield_break();
                }
                while (cursor >= 0) {
                    if (cursor >= AP.length) {
                        logger.info("Σ(*) SUCCESS(%d,%d)=%s", pos0, Ϣ(-1).pos - pos0, AsMemory(Ϣ(-1).subject, pos0, Ϣ(-1).pos));
                        return yield_return(1, new Slice(pos0, Ϣ(-1).pos));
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
        @Override public Generator γ() { return new Generator() {
            int i; Generator _1;
            @Override protected boolean advance() {
                switch (state) {
                    case 0:
                        logger.debug("Π(%s) trying(%d)...", new joined(AP), Ϣ(-1).pos);
                        Ϣ(-1).depth += 1;
                        i = 0;
                        break;
                    case 1: break;
                    default: return yield_break();
                }
                for (; i < AP.length; i++, _1 = null) { // foreach (var P in AP) foreach (var _1 in P.γ()) yield return _1;
                    if (_1 == null) _1 = AP[i].γ();
                    if (_1.MoveNext()) return yield_return(1, _1.Current);
                }
                Ϣ(-1).depth -= 1;
                return yield_break();
            }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _ρ extends PATTERN { // rho, AND, conjunction
        final PATTERN P, Q;
        public _ρ(PATTERN P, PATTERN Q) { this.P = P; this.Q = Q; }
        @Override public String toString() { return "ρ(*2)"; }
        @Override public Generator γ() { return new Generator() {
            int pos0; Generator _P;
            @Override protected boolean advance() {
                switch (state) {
                    case 0:
                        Ϣ(-1).depth += 1; pos0 = Ϣ(-1).pos;
                        _P = P.γ();
                        break;
                    case 1:
                        Ϣ(-1).pos = pos0;
                        break;
                    default: return yield_break();
                }
                while (_P.MoveNext()) {
                    var _1 = _P.Current;
                    int pos1 = Ϣ(-1).pos;
                    Ϣ(-1).pos = pos0;
                    if (Q.γ().MoveNext()) {
                        if (Ϣ(-1).pos == pos1)
                            return yield_return(1, _1);
                    } else Ϣ(-1).pos = pos0;
                }
                Ϣ(-1).depth -= 1;
                return yield_break();
            }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @SuppressWarnings("fallthrough")
    public static final class _π extends PATTERN { // pi, π, optional, SNOBOL4: P | epsilon
        final PATTERN P;
        public _π(PATTERN P) { this.P = P; }
        @Override public String toString() { return "π(" + pformat(P) + ")"; }
        @Override public Generator γ() { return new Generator() {
            Generator _1;
            @Override protected boolean advance() {
                switch (state) {
                    case 0:
                        Ϣ(-1).depth += 1;
                        _1 = P.γ();
                    case 1:
                        if (_1.MoveNext()) return yield_return(1, _1.Current);
                        return yield_return(2, new Slice(Ϣ(-1).pos, Ϣ(-1).pos));
                    case 2:
                        Ϣ(-1).depth -= 1;
                        return yield_break();
                }
                return yield_break();
            }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static class _ARBNO extends PATTERN {
        final PATTERN P;
        public _ARBNO(PATTERN P) { this.P = P; }
        @Override public String toString() { return "ARBNO(" + pformat(P) + ")"; }
        @Override public Generator γ() { return new Generator() {
            int pos0, cursor; List<Generator> Ag;
            @Override protected boolean advance() {
                boolean resumed = false;
                switch (state) {
                    case 0:
                        Ϣ(-1).depth += 1; pos0 = Ϣ(-1).pos;
                        logger.debug("ARBNO(%s) trying(%d)...", P, pos0);
                        cursor = 0;
                        Ag = new ArrayList<>();
                        break;
                    case 1:
                        logger.warning("ARBNO(%s) backtracking(%d)...", P, pos0);
                        resumed = true;
                        break;
                    default: return yield_break();
                }
                while (cursor >= 0) {
                    if (!resumed && cursor >= Ag.size()) {
                        logger.info("ARBNO(%s) SUCCESS(%d,%d)=%s", P, pos0, Ϣ(-1).pos - pos0, AsMemory(Ϣ(-1).subject, pos0, Ϣ(-1).pos));
                        return yield_return(1, new Slice(pos0, Ϣ(-1).pos));
                    }
                    resumed = false;
                    if (cursor >= Ag.size())
                        Ag.add(P.γ());
                    if (Ag.get(cursor).MoveNext())
                        cursor += 1;
                    else {
                        cursor -= 1;
                        Ag.remove(Ag.size() - 1);
                    }
                }
                Ϣ(-1).depth -= 1;
                return yield_break();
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
        @Override public Generator γ() { return new Generator() {
            Generator _1;
            @Override protected boolean advance() {
                if (state == 0) {
                    var P = N.get();
                    _1 = P.γ();
                }
                if (_1.MoveNext()) return yield_return(1, _1.Current);
                return yield_break();
            }
        }; }
    }
}
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
