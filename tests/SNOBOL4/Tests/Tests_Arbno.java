// Tests_Arbno.java — ARBNO, with a trace of the backtracking order
package SNOBOL4.Tests;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import static SNOBOL4.S4.*;
public class Tests_Arbno extends TestBase {
    static final List<String> _output = new ArrayList<>();
    static int pos;
    static String tx = "", sequence = "";
    static boolean print(Object... a) { _output.add(Arrays.stream(a).map(String::valueOf).collect(Collectors.joining(" "))); return true; }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN As                 = Σ(POS(0), ARBNO(σ("a")).δ(v -> sequence = v), RPOS(0));
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN Alist              = Σ( POS(0)
                                               , Π(σ("a"), σ("b"))
                                               , ARBNO(Σ(σ(","), Π(σ("a"), σ("b"))))
                                               , RPOS(0)
                                               );
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN Pairs              = Σ(POS(0), ARBNO(Π(σ("AA"), LEN(2), σ("XX"))), RPOS(0));
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN PAIRS              = Σ( Θ(p -> pos = p), Λ(() -> print("POS try", pos))
                                               , POS(0)
                                               , Λ(() -> print("POS got"))
                                               , ARBNO(Π( Σ(Θ(p -> pos = p), Λ(() -> print("AA try", pos)),     σ("AA").δ(v -> tx = v), Λ(() -> print(tx, "got")))
                                                        , Σ(Θ(p -> pos = p), Λ(() -> print("LEN(2) try", pos)), LEN(2) .δ(v -> tx = v), Λ(() -> print(tx, "got")))
                                                        , Σ(Θ(p -> pos = p), Λ(() -> print("XX try", pos)),     σ("XX").δ(v -> tx = v), Λ(() -> print(tx, "got")))
                                                        ))
                                               , Θ(p -> pos = p), Λ(() -> print("RPOS try", pos))
                                               , RPOS(0)
                                               , Λ(() -> print("RPOS got"))
                                               );
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static String Trace(String s, PATTERN p) { _output.clear(); SEARCH(s, p); return String.join(" | ", _output); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData("")
        @InlineData("a")
        @InlineData("aa")
        @InlineData("aaa")
        @InlineData("aaaa")
        public void As_matches(String s) { sequence = "?"; AssertMatch(s, As); Assert.Equal(s, sequence); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData("b")
        @InlineData("ab")
        @InlineData("ba")
        @InlineData("aab")
        @InlineData("aaab")
        public void As_no_match(String s) { AssertNoMatch(s, As); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData("a")
        @InlineData("b")
        @InlineData("a,a")
        @InlineData("a,b")
        @InlineData("b,a")
        @InlineData("b,b")
        @InlineData("a,a,a")
        @InlineData("b,b,b")
        @InlineData("a,a,a,a")
        public void Alist_matches(String s) { AssertMatch(s, Alist); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData("")
        @InlineData(",a")
        @InlineData("a,")
        @InlineData("a,,a")
        @InlineData("a,c")
        @InlineData("c")
        public void Alist_no_match(String s) { AssertNoMatch(s, Alist); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData("")
        @InlineData("AA")
        @InlineData("XX")
        @InlineData("AB")
        @InlineData("AAXX")
        @InlineData("AABB")
        @InlineData("XXAA")
        @InlineData("AABBCC")
        public void Pairs_matches(String s) { AssertMatch(s, Pairs); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData("CCXXAA$")
        @InlineData("A")
        @InlineData("AAA")
        public void Pairs_no_match(String s) { AssertNoMatch(s, Pairs); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData({"", "POS try 0 | POS got | RPOS try 0 | RPOS got"})
        @InlineData({"AB", "POS try 0 | POS got | RPOS try 0 | AA try 0 | LEN(2) try 0 | AB got | RPOS try 2 | RPOS got"})
        @InlineData({"AAXX", "POS try 0 | POS got | RPOS try 0 | AA try 0 | AA got | RPOS try 2 | AA try 2 | LEN(2) try 2 | XX got | RPOS try 4 | RPOS got"})
        public void PAIRS_trace_matches(String s, String expected) { Assert.Equal(expected, Trace(s, PAIRS)); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData({"AAA", "POS try 0 | POS got | RPOS try 0 | AA try 0 | AA got | RPOS try 2 | AA try 2 | LEN(2) try 2 | XX try 2 | LEN(2) try 0 | AA got | RPOS try 2 | AA try 2 | LEN(2) try 2"
                          + " | XX try 2 | XX try 0 | POS try 1 | POS try 2 | POS try 3"})
        @InlineData({"CCXXAA$", "POS try 0 | POS got | RPOS try 0 | AA try 0 | LEN(2) try 0 | CC got | RPOS try 2 | AA try 2 | LEN(2) try 2 | XX got | RPOS try 4 | AA try 4 | AA got"
                              + " | RPOS try 6 | AA try 6 | LEN(2) try 6 | XX try 6 | LEN(2) try 4 | AA got | RPOS try 6 | AA try 6 | LEN(2) try 6 | XX try 6 | XX try 4 | XX try 2"
                              + " | XX got | RPOS try 4 | AA try 4 | AA got | RPOS try 6 | AA try 6 | LEN(2) try 6 | XX try 6 | LEN(2) try 4 | AA got | RPOS try 6 | AA try 6"
                              + " | LEN(2) try 6 | XX try 6 | XX try 4 | XX try 0 | POS try 1 | POS try 2 | POS try 3 | POS try 4 | POS try 5 | POS try 6 | POS try 7"})
        public void PAIRS_trace_no_match(String s, String expected) { Assert.Equal(expected, Trace(s, PAIRS)); }
}
