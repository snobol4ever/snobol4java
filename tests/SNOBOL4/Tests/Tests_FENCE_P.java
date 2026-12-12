// Tests_FENCE_P.java — FENCE(P), FENCE() and ABORT; mirrors SNOBOL4python tests/test_fence_p.py case for case
package SNOBOL4.Tests;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import static SNOBOL4.S4.*;
public class Tests_FENCE_P extends TestBase {
    static String X = "-", Y = "-", M = "-", STR = "-";
    static boolean fired;
    static int N;
    static final List<String> output = new ArrayList<>();
    static List<Object> tree;
    static final Consumer<String> x = v -> X = v, y = v -> Y = v, m = v -> M = v;
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN f_A1           = Σ(FENCE(Π(σ("a"), σ("ab"))), RPOS(0));
    static final PATTERN f_A2           = FENCE(Π(σ("a"), σ("ab"))).Δ(m);
    static final PATTERN f_A3           = Σ(FENCE(Π(Σ(σ("a"), σ("x")), σ("ab"))).Δ(m), RPOS(0));
    static final PATTERN f_A4           = Σ(Π(Σ(FENCE(σ("a")), σ("x")), σ("ab")).Δ(m), RPOS(0));
    static final PATTERN f_A5           = Π(Σ(FENCE(Π(σ("a"), σ("ab")).Δ(x)), RPOS(0)), σ("ab")).Δ(m);
    static final PATTERN f_A6           = Π(Σ(FENCE(Σ(σ("a").Δ(x), σ("b").Δ(y))), σ("z")), σ("ab")).Δ(m);
    static final PATTERN f_A7           = Π(FENCE(σ("x")), σ("ab"));
    static final PATTERN f_A8           = Σ(ARBNO(FENCE(Π(σ("a"), σ("aa")))).Δ(m), RPOS(0));
    static final PATTERN f_A9           = Π(FENCE(Σ(σ("a"), ABORT())), σ("ab")).Δ(m);
    static final PATTERN f_A10          = Π(FENCE(Σ(σ("a"), FENCE(), σ("x"))), σ("ab")).Δ(m);
    static final PATTERN f_A11          = FENCE(Π(Σ(FENCE(Π(σ("a"), σ("ab"))), σ("c")), σ("abc"))).Δ(m);
    static final PATTERN f_A12          = Π(FENCE(Π(σ("a"), σ("ab"))).Δ(m), σ("ab").Δ(x));
    static final PATTERN f_A13          = Π(Σ(FENCE(ε().Δ(x)), σ("z")), σ("b")).Δ(m);
    static final PATTERN f_A14          = Π(Σ(FENCE(Σ(σ("a"), FENCE())), σ("x")), σ("ab")).Δ(m);
    static final PATTERN f_U1           = Σ(Σ(FENCE(Π(σ("a"), σ("ab"))), σ("b")).Δ(m), RPOS(0));
    static final PATTERN f_U2           = Σ(FENCE(Π(σ("a"), σ("ab"))), RPOS(0)).Δ(m);
    static final PATTERN f_U3           = Σ(Σ(FENCE(σ("a")), FENCE(), σ("b")).Δ(m), RPOS(0));
    static final PATTERN f_S1           = Σ(FENCE(SUCCEED()), FAIL());
    static final PATTERN f_S2           = Π(Σ(FENCE(σ("a").δ(x)), σ("z")), σ("ab")).Δ(m);
    static final PATTERN f_S3           = Σ(FENCE(SUCCEED()), σ("z").Δ(m));
    static final PATTERN f_L1           = Π(Σ(FENCE(λ(() -> fired = true)), σ("z")), σ("b"));
    static final PATTERN f_L2           = Σ(FENCE(λ(() -> fired = true)), σ("b"));
    static final PATTERN f_M            = Σ(FENCE(Π(BREAK(","), REM())).δ(v -> STR = v), Λ(() -> !STR.equals("")));
    static final PATTERN f_M3           = Σ(Π(BREAK(","), REM()).δ(v -> STR = v), Λ(() -> !STR.equals("")));
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // SPITBOL manual, ch. 9 pp. 125-127: the FENCE variable (here FENCE()) and the FENCE(P) function.
    static final PATTERN f_T1           = Σ(ANY("AB"), FENCE(), σ("+"));                    // '1AB+' ? ANY('AB') FENCE '+'
    static final PATTERN f_T1C          = Σ(ANY("AB"), σ("+"));
    static final PATTERN f_T2           = Σ(FENCE(), σ("B"));                               // 'ABC' ? FENCE 'B'
    static final PATTERN f_T2C          = σ("B");
    static final PATTERN f_T3P          = FENCE(Π(Σ(TAB(() -> N + 1).δ(v -> output.add(v)), Θ(n -> N = n)), ABORT())); // P = FENCE(TAB(*(N + 1)) $ OUTPUT @N | ABORT)
    static final PATTERN f_T3           = Σ(POS(0), Θ(n -> N = n), SUCCEED(), f_T3P, FAIL()); // "abcd" ? POS(0) $ N SUCCEED P FAIL
    static final PATTERN f_T3CP         = Π(Σ(TAB(() -> N + 1).δ(v -> output.add(v)), Θ(n -> N = n)), ABORT());
    static final PATTERN f_T3C          = Σ(POS(0), Θ(n -> N = n), SUCCEED(), f_T3CP, FAIL());
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN f_R1           = Σ( nPush()
                                           , Π(Σ(FENCE(Σ(Shift("t"), nInc())), σ("z")), Σ(σ("b"), Shift("u"), nInc()))
                                           , Reduce("R")
                                           , nPop()
                                           , Pop(t -> tree = t)
                                           );
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static void Reset() { X = Y = M = STR = "-"; fired = false; tree = null; }
    static String Show(Slice r) { return (r == null ? "null" : r.toString()) + " X=" + X + " Y=" + Y + " M=" + M; }
    static String Match(String s, PATTERN p) { Reset(); return Show(MATCH(s, p)); }
    static String Search(String s, PATTERN p) { Reset(); return Show(SEARCH(s, p)); }
    static String Bounded(Supplier<String> f) {
        try { return CompletableFuture.supplyAsync(f).get(5, TimeUnit.SECONDS); }
        catch (TimeoutException e) { return "timeout"; }
        catch (Exception e) { throw new RuntimeException(e); }
    }
    static String Tree(Object o) { return o instanceof List<?> l ? "(" + l.stream().map(Tests_FENCE_P::Tree).collect(Collectors.joining(" ")) + ")" : o.toString(); }
    static String ToString(Slice r) { return r == null ? null : r.toString(); } // C#'s r?.ToString()
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void A1_alternative_inside_FENCE_is_not_retried() { Assert.Equal("null X=- Y=- M=-", Match("ab", f_A1)); }
    @Fact public void A2_FENCE_succeeds_with_first_match_of_P() { Assert.Equal("[0:1] X=- Y=- M=a", Match("ab", f_A2)); }
    @Fact public void A3_P_backtracks_internally_to_find_first_match() { Assert.Equal("[0:2] X=- Y=- M=ab", Match("ab", f_A3)); }
    @Fact public void A4_backtracking_past_FENCE_is_allowed() { Assert.Equal("[0:2] X=- Y=- M=ab", Match("ab", f_A4)); }
    @Fact public void A5_conditional_capture_inside_failed_FENCE_never_fires() { Assert.Equal("[0:2] X=- Y=- M=ab", Match("ab", f_A5)); }
    @Fact public void A6_cursor_restored_after_FENCE_fails() { Assert.Equal("[0:2] X=- Y=- M=ab", Match("ab", f_A6)); }
    @Fact public void A7_FENCE_fails_when_P_fails() { Assert.Equal("[0:2] X=- Y=- M=-", Match("ab", f_A7)); }
    @Fact public void A8_FENCE_inside_ARBNO() { Assert.Equal("[0:3] X=- Y=- M=aaa", Match("aaa", f_A8)); }
    @Fact public void A9_ABORT_inside_P_aborts_match() { Assert.Equal("null X=- Y=- M=-", Match("ab", f_A9)); }
    @Fact public void A10_FENCE_pattern_inside_P_aborts_match() { Assert.Equal("null X=- Y=- M=-", Match("ab", f_A10)); }
    @Fact public void A11_nested_FENCE() { Assert.Equal("[0:3] X=- Y=- M=abc", Match("abc", f_A11)); }
    @Fact public void A12_alternative_after_successful_FENCE_not_taken() { Assert.Equal("[0:1] X=- Y=- M=a", Match("ab", f_A12)); }
    @Fact public void A13_null_capture_inside_failed_FENCE_never_fires() { Assert.Equal("[0:1] X=- Y=- M=b", Match("b", f_A13)); }
    @Fact public void A14_FENCE_pattern_inside_committed_P_is_not_reached() { Assert.Equal("[0:2] X=- Y=- M=ab", Match("ab", f_A14)); }
    @Fact public void U1_search_tries_next_start_position() { Assert.Equal("[1:3] X=- Y=- M=ab", Search("aab", f_U1)); }
    @Fact public void U2_search_fails_when_only_retry_is_inside_FENCE() { Assert.Equal("null X=- Y=- M=-", Search("xab", f_U2)); }
    @Fact public void U3_FENCE_pattern_still_aborts_search() { Assert.Equal("null X=- Y=- M=-", Search("aab", f_U3)); }
    @Fact public void S1_SUCCEED_inside_FENCE_is_not_retried() { Assert.Equal("null X=- Y=- M=-", Bounded(() -> Match("x", f_S1))); }
    @Fact public void S2_immediate_capture_inside_P_is_not_undone() { Assert.Equal("[0:2] X=a Y=- M=ab", Match("ab", f_S2)); }
    @Fact public void S3_search_continues_past_FENCE_of_SUCCEED() { Assert.Equal("[2:3] X=- Y=- M=z", Bounded(() -> Search("xyz", f_S3))); }
    @Fact public void L1_λ_inside_failed_FENCE_never_runs() { Reset(); Assert.Equal("[0:1]", ToString(MATCH("b", f_L1))); Assert.False(fired); }
    @Fact public void L2_λ_inside_successful_FENCE_runs() { Reset(); Assert.Equal("[0:1]", ToString(MATCH("b", f_L2))); Assert.True(fired); }
    @Fact public void R1_Shift_and_nInc_inside_failed_FENCE_are_discarded() { Reset(); Assert.NotNull(MATCH("b", f_R1)); Assert.Equal("(R (u))", Tree(tree)); }
    @Fact public void M1_manual_example_comma_first_fails() { Reset(); Assert.Null(MATCH(",abc", f_M)); Assert.Equal("", STR); }
    @Fact public void M2_manual_example_text_before_comma() { Reset(); Assert.Equal("[0:2]", ToString(MATCH("ab,c", f_M))); Assert.Equal("ab", STR); }
    @Fact public void M3_without_FENCE_REM_is_tried() { Reset(); Assert.Equal("[0:4]", ToString(MATCH(",abc", f_M3))); Assert.Equal(",abc", STR); }
    @Fact public void T1_FENCE_variable_fails_the_whole_match() { Assert.Equal("null X=- Y=- M=-", Search("1AB+", f_T1)); }
    @Fact public void T1C_without_FENCE_search_finds_B_plus() { Assert.Equal("[2:4] X=- Y=- M=-", Search("1AB+", f_T1C)); }
    @Fact public void T2_leading_FENCE_variable_anchors_the_match() { Assert.Equal("null X=- Y=- M=-", Search("ABC", f_T2)); }
    @Fact public void T2C_without_FENCE_search_finds_B() { Assert.Equal("[1:2] X=- Y=- M=-", Search("ABC", f_T2C)); }
    @Fact public void T3_FENCE_function_hides_ABORT_when_backing_up() {
        output.clear(); Assert.Equal("null", Bounded(() -> { var r = SEARCH("abcd", f_T3); return r == null ? "null" : r.toString(); }));
        Assert.Equal(List.of("a", "ab", "abc", "abcd"), output);
    }
    @Fact public void T3C_without_FENCE_ABORT_is_seen_when_backing_up() {
        output.clear(); Assert.Null(SEARCH("abcd", f_T3C));
        Assert.Equal(List.of("a"), output);
    }
}
