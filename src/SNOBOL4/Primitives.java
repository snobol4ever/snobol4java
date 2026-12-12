// Primitives.java — primitive patterns: strings, positions, arbitrary, zero-width
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
package SNOBOL4;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import SNOBOL4.Trace.logger;
import static SNOBOL4.Trace.AsMemory;
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
public class Primitives extends Core {
    Primitives() { }
    public static PATTERN σ(String s)                   { return new _σ(s); }
    public static PATTERN σ(Supplier<String> s)         { return new _σ(s); }
    public static PATTERN ANY(String chars)             { return new _ANY(chars); }
    public static PATTERN ANY(Supplier<String> chars)   { return new _ANY(chars); }
    public static PATTERN NOTANY(String chars)          { return new _NOTANY(chars); }
    public static PATTERN NOTANY(Supplier<String> chars){ return new _NOTANY(chars); }
    public static PATTERN SPAN(String chars)            { return new _SPAN(chars); }
    public static PATTERN SPAN(Supplier<String> chars)  { return new _SPAN(chars); }
    public static PATTERN NSPAN(String chars)           { return new _NSPAN(chars); }
    public static PATTERN NSPAN(Supplier<String> chars) { return new _NSPAN(chars); }
    public static PATTERN BREAK(String chars)           { return new _BREAK(chars); }
    public static PATTERN BREAK(Supplier<String> chars) { return new _BREAK(chars); }
    public static PATTERN BREAKX(String chars)          { return new _BREAKX(chars); }
    public static PATTERN BREAKX(Supplier<String> chars){ return new _BREAKX(chars); }
    public static PATTERN POS(int n)                    { return new _POS(n); }
    public static PATTERN POS(IntSupplier n)            { return new _POS(n); }
    public static PATTERN RPOS(int n)                   { return new _RPOS(n); }
    public static PATTERN RPOS(IntSupplier n)           { return new _RPOS(n); }
    public static PATTERN LEN(int n)                    { return new _LEN(n); }
    public static PATTERN LEN(IntSupplier n)            { return new _LEN(n); }
    public static PATTERN TAB(int n)                    { return new _TAB(n); }
    public static PATTERN TAB(IntSupplier n)            { return new _TAB(n); }
    public static PATTERN RTAB(int n)                   { return new _RTAB(n); }
    public static PATTERN RTAB(IntSupplier n)           { return new _RTAB(n); }
    public static PATTERN REM()                         { return new _REM(); }
    public static PATTERN ARB()                         { return new _ARB(); }
    public static PATTERN MARB()                        { return new _MARB(); }
    public static PATTERN BAL()                         { return new _BAL(); }
    public static PATTERN ε()                           { return new _ε(); }
    public static PATTERN FAIL()                        { return new _FAIL(); }
    public static PATTERN ABORT()                       { return new _ABORT(); }
    public static PATTERN SUCCEED()                     { return new _SUCCEED(); }
    public static PATTERN α()                           { return new _α(); }
    public static PATTERN ω()                           { return new _ω(); }
    public static PATTERN FENCE()                       { return new _FENCE(); }
    public static PATTERN FENCE(Object P)               { return new _FENCE(pattern(P)); }
    static boolean contains(String chars, char c) { return chars.indexOf(c) >= 0; } // C#'s chars.Contains(c)
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _σ extends PATTERN { // sigma, σ, sequence of characters, string pattern
        final Object s;
        public _σ(Object s) { this.s = s; }
        @Override public String toString() { return "σ(" + pformat(s) + ")"; }
        @Override public Generator γ() { return new Generator() {
            int pos0; String s;
            @Override protected boolean advance() { switch (state) {
                case 0:
                    pos0 = Ϣ(-1).pos;
                    s = str(_σ.this.s);
                    logger.debug("σ(%r) trying(%d)", s, pos0);
                    if (pos0 + s.length() <= Ϣ(-1).subject.length()) {
                        if (Ϣ(-1).subject.startsWith(s, pos0)) {
                            logger.info("σ(%r) SUCCESS(%d,%d)=", s, Ϣ(-1).pos, s.length());
                            Ϣ(-1).pos += s.length();
                            return yield_return(1, new Slice(pos0, Ϣ(-1).pos));
                        }
                    }
                    return yield_break();
                case 1:
                    logger.warning("σ(%r) backtracking(%d,%d)...", s, pos0, Ϣ(-1).pos);
                    Ϣ(-1).pos = pos0;
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _ANY extends PATTERN {
        final Object chars;
        public _ANY(Object chars) { this.chars = chars; }
        @Override public String toString() { return "ANY(" + pformat(chars) + ")"; }
        @Override public Generator γ() { return new Generator() {
            String chars;
            @Override protected boolean advance() { switch (state) {
                case 0:
                    chars = str(_ANY.this.chars);
                    logger.debug("ANY(%r) trying(%d)", chars, Ϣ(-1).pos);
                    if (Ϣ(-1).pos < Ϣ(-1).subject.length()) {
                        if (contains(chars, Ϣ(-1).subject.charAt(Ϣ(-1).pos))) {
                            logger.info("ANY(%r) SUCCESS(%d,%d)=%s", chars, Ϣ(-1).pos, 1, Ϣ(-1).subject.charAt(Ϣ(-1).pos));
                            Ϣ(-1).pos += 1;
                            return yield_return(1, new Slice(Ϣ(-1).pos - 1, Ϣ(-1).pos));
                        }
                    }
                    return yield_break();
                case 1:
                    logger.warning("ANY(%r) backtracking(%d,%d)...", chars, Ϣ(-1).pos - 1, Ϣ(-1).pos);
                    Ϣ(-1).pos -= 1;
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _NOTANY extends PATTERN {
        final Object chars;
        public _NOTANY(Object chars) { this.chars = chars; }
        @Override public String toString() { return "NOTANY(" + pformat(chars) + ")"; }
        @Override public Generator γ() { return new Generator() {
            String chars;
            @Override protected boolean advance() { switch (state) {
                case 0:
                    chars = str(_NOTANY.this.chars);
                    logger.debug("NOTANY(%r) trying(%d)", chars, Ϣ(-1).pos);
                    if (Ϣ(-1).pos < Ϣ(-1).subject.length()) {
                        if (!contains(chars, Ϣ(-1).subject.charAt(Ϣ(-1).pos))) {
                            logger.info("NOTANY(%r) SUCCESS(%d,%d)=%s", chars, Ϣ(-1).pos, 1, Ϣ(-1).subject.charAt(Ϣ(-1).pos));
                            Ϣ(-1).pos += 1;
                            return yield_return(1, new Slice(Ϣ(-1).pos - 1, Ϣ(-1).pos));
                        }
                    }
                    return yield_break();
                case 1:
                    logger.warning("NOTANY(%r) backtracking(%d,%d)...", chars, Ϣ(-1).pos - 1, Ϣ(-1).pos);
                    Ϣ(-1).pos -= 1;
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _SPAN extends PATTERN {
        final Object chars;
        public _SPAN(Object chars) { this.chars = chars; }
        @Override public String toString() { return "SPAN(" + pformat(chars) + ")"; }
        @Override public Generator γ() { return new Generator() {
            int pos0; String chars;
            @Override protected boolean advance() { switch (state) {
                case 0:
                    pos0 = Ϣ(-1).pos;
                    chars = str(_SPAN.this.chars);
                    logger.debug("SPAN(%r) trying(%d)", chars, pos0);
                    while (true) {
                        if (Ϣ(-1).pos >= Ϣ(-1).subject.length()) break;
                        if (contains(chars, Ϣ(-1).subject.charAt(Ϣ(-1).pos)))
                            Ϣ(-1).pos += 1;
                        else break;
                    }
                    if (Ϣ(-1).pos > pos0) {
                        logger.info("SPAN(%r) SUCCESS(%d,%d)=%s", chars, pos0, Ϣ(-1).pos - pos0, AsMemory(Ϣ(-1).subject, pos0, Ϣ(-1).pos));
                        return yield_return(1, new Slice(pos0, Ϣ(-1).pos));
                    }
                    return yield_break();
                case 1:
                    logger.warning("SPAN(%r) backtracking(%d,%d)...", chars, pos0, Ϣ(-1).pos);
                    Ϣ(-1).pos = pos0;
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _NSPAN extends PATTERN {
        final Object chars;
        public _NSPAN(Object chars) { this.chars = chars; }
        @Override public String toString() { return "NSPAN(" + pformat(chars) + ")"; }
        @Override public Generator γ() { return new Generator() {
            int pos0; String chars;
            @Override protected boolean advance() { switch (state) {
                case 0:
                    pos0 = Ϣ(-1).pos;
                    chars = str(_NSPAN.this.chars);
                    while (Ϣ(-1).pos < Ϣ(-1).subject.length() && contains(chars, Ϣ(-1).subject.charAt(Ϣ(-1).pos)))
                        Ϣ(-1).pos += 1;
                    return yield_return(1, new Slice(pos0, Ϣ(-1).pos));
                case 1:
                    Ϣ(-1).pos = pos0;
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _BREAK extends PATTERN {
        final Object chars;
        public _BREAK(Object chars) { this.chars = chars; }
        @Override public String toString() { return "BREAK(" + pformat(chars) + ")"; }
        @Override public Generator γ() { return new Generator() {
            int pos0; String chars;
            @Override protected boolean advance() { switch (state) {
                case 0:
                    pos0 = Ϣ(-1).pos;
                    chars = str(_BREAK.this.chars);
                    logger.debug("BREAK(%r) SUCCESS(%d)", chars, pos0);
                    while (true) {
                        if (Ϣ(-1).pos >= Ϣ(-1).subject.length()) break;
                        if (!contains(chars, Ϣ(-1).subject.charAt(Ϣ(-1).pos)))
                            Ϣ(-1).pos += 1;
                        else break;
                    }
                    if (Ϣ(-1).pos < Ϣ(-1).subject.length()) {
                        logger.info("BREAK(%r) SUCCESS(%d,%d)=%s", chars, pos0, Ϣ(-1).pos - pos0, AsMemory(Ϣ(-1).subject, pos0, Ϣ(-1).pos));
                        return yield_return(1, new Slice(pos0, Ϣ(-1).pos));
                    }
                    return yield_break();
                case 1:
                    logger.warning("BREAK(%r) backtracking(%d,%d)...", chars, pos0, Ϣ(-1).pos);
                    Ϣ(-1).pos = pos0;
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // Like BREAK but on backtrack advances past the break character and rescans.
    //
    // Mirrors CSNOBOL4 isnobol4.c L_BRKX / L_BRKXF logic:
    //   - L_BRKX: scan forward until a char in the break set is found, yield that
    //     position, then push a backtrack frame (L_BRKXF) that remembers where we are.
    //   - L_BRKXF: on backtrack, step the cursor ONE past the break character that
    //     was matched, then re-enter L_BRKX to find the *next* break character.
    //
    // BREAK yields once and fails on backtrack.
    // BREAKX yields at every break-char position until the subject is exhausted.
    public static final class _BREAKX extends PATTERN {
        final Object chars;
        public _BREAKX(Object chars) { this.chars = chars; }
        @Override public String toString() { return "BREAKX(" + pformat(chars) + ")"; }
        @Override public Generator γ() { return new Generator() {
            int pos0_entry, scan_pos, p; String chars, subject;
            @Override protected boolean advance() { switch (state) {
                case 0:
                    // Resolve chars once (mirrors L_ABNS charset resolution)
                    pos0_entry = Ϣ(-1).pos;         // save entry position for restore on exhaustion
                    chars = str(_BREAKX.this.chars);
                    subject = Ϣ(-1).subject;
                    // scan_from mirrors L_BRKX: advance until a break-set char is found
                    // yield that position, then L_BRKXF steps ONE past the break char and loops.
                    scan_pos = Ϣ(-1).pos;           // outer cursor at match entry
                    break;
                case 1:
                    // --- L_BRKXF: backtrack frame fires; advance ONE past break char ---
                    logger.warning("BREAKX(%r) backtracking, stepping past break char at %d", chars, p);
                    scan_pos = p + 1;               // skip the break character (TXSP += ONECL)
                    break;
                default: return yield_break();
            }
            while (true) {
                // --- L_BRKX: scan forward from scan_pos to next break char ---
                p = scan_pos;
                while (p < subject.length() && !contains(chars, subject.charAt(p)))
                    p += 1;
                if (p >= subject.length())
                    break;                          // no break char found: exhausted, done
                // Found a break char at p; yield the span [scan_pos, p)
                Ϣ(-1).pos = p;
                logger.info("BREAKX(%r) SUCCESS(%d,%d)=%s", chars, scan_pos, p, AsMemory(subject, scan_pos, p));
                return yield_return(1, new Slice(scan_pos, p));
            }
            // All positions exhausted — restore cursor to original entry position (mirrors BREAK)
            Ϣ(-1).pos = pos0_entry;
            return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _POS extends PATTERN {
        final Object n;
        public _POS(Object n) { this.n = n; }
        @Override public String toString() { return "POS(" + pformat(n) + ")"; }
        @Override public Generator γ() { return new Generator() {
            int n;
            @Override protected boolean advance() { switch (state) {
                case 0:
                    n = int_(_POS.this.n);
                    if (Ϣ(-1).pos == n) {
                        logger.info("POS(%d) SUCCESS(%d,%d)=", n, Ϣ(-1).pos, 0);
                        return yield_return(1, new Slice(Ϣ(-1).pos, Ϣ(-1).pos));
                    }
                    return yield_break();
                case 1:
                    logger.warning("POS(%d) backtracking...", n);
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _RPOS extends PATTERN {
        final Object n;
        public _RPOS(Object n) { this.n = n; }
        @Override public String toString() { return "RPOS(" + pformat(n) + ")"; }
        @Override public Generator γ() { return new Generator() {
            int n;
            @Override protected boolean advance() { switch (state) {
                case 0:
                    n = int_(_RPOS.this.n);
                    if (Ϣ(-1).pos == Ϣ(-1).subject.length() - n) {
                        logger.info("RPOS(%d) SUCCESS(%d,%d)=", n, Ϣ(-1).pos, 0);
                        return yield_return(1, new Slice(Ϣ(-1).pos, Ϣ(-1).pos));
                    }
                    return yield_break();
                case 1:
                    logger.warning("RPOS(%d) backtracking...", n);
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _LEN extends PATTERN {
        final Object n;
        public _LEN(Object n) { this.n = n; }
        @Override public String toString() { return "LEN(" + pformat(n) + ")"; }
        @Override public Generator γ() { return new Generator() {
            int n;
            @Override protected boolean advance() { switch (state) {
                case 0:
                    n = int_(_LEN.this.n);
                    if (Ϣ(-1).pos + n <= Ϣ(-1).subject.length()) {
                        logger.info("LEN(%d) SUCCESS(%d,%d)=%s", n, Ϣ(-1).pos, n, AsMemory(Ϣ(-1).subject, Ϣ(-1).pos, Ϣ(-1).pos + n));
                        Ϣ(-1).pos += n;
                        return yield_return(1, new Slice(Ϣ(-1).pos - n, Ϣ(-1).pos));
                    }
                    return yield_break();
                case 1:
                    Ϣ(-1).pos -= n;
                    logger.warning("LEN(%d) backtracking(%d)...", n, Ϣ(-1).pos);
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _TAB extends PATTERN {
        final Object n;
        public _TAB(Object n) { this.n = n; }
        @Override public String toString() { return "TAB(" + pformat(n) + ")"; }
        @Override public Generator γ() { return new Generator() {
            int n, pos0;
            @Override protected boolean advance() { switch (state) {
                case 0:
                    n = int_(_TAB.this.n);
                    if (n <= Ϣ(-1).subject.length()) {
                        if (n >= Ϣ(-1).pos) {
                            pos0 = Ϣ(-1).pos;
                            Ϣ(-1).pos = n;
                            return yield_return(1, new Slice(pos0, n));
                        }
                    }
                    return yield_break();
                case 1:
                    Ϣ(-1).pos = pos0;
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _RTAB extends PATTERN {
        final Object n;
        public _RTAB(Object n) { this.n = n; }
        @Override public String toString() { return "RTAB(" + pformat(n) + ")"; }
        @Override public Generator γ() { return new Generator() {
            int n, pos0;
            @Override protected boolean advance() { switch (state) {
                case 0:
                    n = int_(_RTAB.this.n);
                    if (n <= Ϣ(-1).subject.length()) {
                        n = Ϣ(-1).subject.length() - n;
                        if (n >= Ϣ(-1).pos) {
                            pos0 = Ϣ(-1).pos;
                            Ϣ(-1).pos = n;
                            return yield_return(1, new Slice(pos0, n));
                        }
                    }
                    return yield_break();
                case 1:
                    Ϣ(-1).pos = pos0;
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _REM extends PATTERN {
        @Override public String toString() { return "REM()"; }
        @Override public Generator γ() { return new Generator() {
            int pos0;
            @Override protected boolean advance() { switch (state) {
                case 0:
                    pos0 = Ϣ(-1).pos;
                    Ϣ(-1).pos = Ϣ(-1).subject.length();
                    return yield_return(1, new Slice(pos0, Ϣ(-1).pos));
                case 1:
                    Ϣ(-1).pos = pos0;
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static class _ARB extends PATTERN { // ARB
        @Override public String toString() { return "ARB()"; }
        @Override public Generator γ() { return new Generator() {
            int pos0;
            @Override protected boolean advance() { switch (state) {
                case 0: pos0 = Ϣ(-1).pos; break;
                case 1: Ϣ(-1).pos += 1; break;
                default: return yield_break();
            }
            while (Ϣ(-1).pos <= Ϣ(-1).subject.length()) {
                return yield_return(1, new Slice(pos0, Ϣ(-1).pos));
            }
            Ϣ(-1).pos = pos0;
            return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _MARB extends _ARB { }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _BAL extends PATTERN { // BAL
        @Override public String toString() { return "BAL()"; }
        @Override public Generator γ() { return new Generator() {
            int pos0, nest;
            @Override protected boolean advance() { switch (state) {
                case 0: pos0 = Ϣ(-1).pos; nest = 0; Ϣ(-1).pos += 1; break;
                case 1: Ϣ(-1).pos += 1; break;
                default: return yield_break();
            }
            while (Ϣ(-1).pos <= Ϣ(-1).subject.length()) {
                char ch = Ϣ(-1).subject.charAt(Ϣ(-1).pos - 1);
                switch (ch) {
                    case '(': nest += 1; break;
                    case ')': nest -= 1; break;
                }
                if (nest < 0) break;
                else if (nest > 0 && Ϣ(-1).pos >= Ϣ(-1).subject.length()) break;
                else if (nest == 0) return yield_return(1, new Slice(pos0, Ϣ(-1).pos));
                Ϣ(-1).pos += 1;
            }
            Ϣ(-1).pos = pos0;
            return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _ε extends PATTERN { // epsilon, null string, zero-length string
        @Override public String toString() { return "ε()"; }
        @Override public Generator γ() { return new Generator() {
            @Override protected boolean advance() { switch (state) {
                case 0: return yield_return(1, new Slice(Ϣ(-1).pos, Ϣ(-1).pos));
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _FAIL extends PATTERN {
        @Override public String toString() { return "FAIL()"; }
        @Override public Generator γ() { return new Generator() {
            @Override protected boolean advance() { return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _ABORT extends PATTERN {
        @Override public String toString() { return "ABORT()"; }
        @Override public Generator γ() { throw new F("ABORT()"); }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _SUCCEED extends PATTERN {
        @Override public String toString() { return "SUCCEED()"; }
        @Override public Generator γ() { return new Generator() {
            @Override protected boolean advance() {
                return yield_return(1, new Slice(Ϣ(-1).pos, Ϣ(-1).pos)); // while (true) yield return
            }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _α extends PATTERN {
        @Override public String toString() { return "α()"; }
        @Override public Generator γ() { return new Generator() {
            @Override protected boolean advance() { switch (state) {
                case 0:
                    if ((Ϣ(-1).pos == 0) ||
                        (Ϣ(-1).pos > 0 && Ϣ(-1).subject.charAt(Ϣ(-1).pos - 1) == '\n'))
                        return yield_return(1, new Slice(Ϣ(-1).pos, Ϣ(-1).pos));
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static final class _ω extends PATTERN {
        @Override public String toString() { return "ω()"; }
        @Override public Generator γ() { return new Generator() {
            @Override protected boolean advance() { switch (state) {
                case 0:
                    if ((Ϣ(-1).pos == Ϣ(-1).subject.length()) ||
                        (Ϣ(-1).pos < Ϣ(-1).subject.length() && Ϣ(-1).subject.charAt(Ϣ(-1).pos) == '\n'))
                        return yield_return(1, new Slice(Ϣ(-1).pos, Ϣ(-1).pos));
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // FENCE(P): only the first match of P is seen.  Backtracking into FENCE(P) does not
    // resume P (its alternatives are fenced off); it fails, and the matcher backs up past it.
    // FENCE(): matches the null string; backtracking into it aborts the entire match.
    public static final class _FENCE extends PATTERN { // FENCE and FENCE(P)
        final PATTERN P;
        public _FENCE() { this(null); }
        public _FENCE(PATTERN P) { this.P = P; }
        @Override public String toString() { return "FENCE(" + pformat(P) + ")"; }
        @Override public Generator γ() { return new Generator() {
            int pos0, depth0, cstack0;
            @Override protected boolean advance() { switch (state) {
                case 0:
                    if (P != null) {
                        pos0 = Ϣ(-1).pos; depth0 = Ϣ(-1).depth; cstack0 = Ϣ(-1).cstack.size();
                        var _1 = P.γ();
                        if (_1.MoveNext()) {
                            logger.info("FENCE(%s) SUCCESS", P);
                            return yield_return(1, _1.Current);
                        }
                        return yield_break();
                    } else {
                        logger.info("FENCE() SUCCESS");
                        return yield_return(2, new Slice(Ϣ(-1).pos, Ϣ(-1).pos));
                    }
                case 1:
                    logger.warning("FENCE(%s) backtracking...", P);
                    Ϣ(-1).cstack.subList(cstack0, Ϣ(-1).cstack.size()).clear(); // P is never resumed, so discard what its match queued
                    Ϣ(-1).depth = depth0;
                    Ϣ(-1).pos = pos0;
                    return yield_break();
                case 2:
                    logger.warning("FENCE() backtracking...");
                    throw new F("FENCE()");
            } return yield_break(); }
        }; }
    }
}
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
