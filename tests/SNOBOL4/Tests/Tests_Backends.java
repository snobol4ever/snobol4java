// Tests_Backends.java — SNOBOL4python tests/test_backends.py: Java has the one (pure) backend
package SNOBOL4.Tests;
import java.util.List;
import java.util.function.Supplier;
import static SNOBOL4.S4.*;
public class Tests_Backends extends TestBase {
    static String result = "", imm_result = "", tail = "";
    static Slice slice(int start, int stop) { return new Slice(start, stop); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void epsilon_matches_empty()       { Assert.Equal(slice(0, 0), SEARCH("",    ε())); }
    @Fact public void epsilon_matches_anywhere()    { Assert.Equal(slice(0, 0), SEARCH("abc", ε())); }
    @Fact public void sigma_found()                 { Assert.Equal(slice(4, 9), SEARCH("say hello", σ("hello"))); }
    @Fact public void sigma_not_found()             { Assert.Null(SEARCH("goodbye", σ("hello"))); }
    @Fact public void sigma_1_char()                { Assert.Equal(slice(1, 2), SEARCH("axb",    σ("x"))); }
    @Fact public void sigma_2_char()                { Assert.Equal(slice(4, 6), SEARCH("say hi", σ("hi"))); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void fail_always_fails()           { Assert.Null(SEARCH("abc", FAIL())); }
    @Fact public void succeed_matches_empty()       { Assert.Equal(slice(0, 0), SEARCH("abc", SUCCEED())); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void alpha_at_start()              { Assert.Equal(slice(0, 0), SEARCH("hello", α())); }
    @Fact public void omega_at_end()                { Assert.Equal(slice(5, 5), SEARCH("hello", ω())); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void any_vowel_in_hello()          { Assert.Equal(slice(1, 2), SEARCH("hello", ANY("aeiou"))); }
    @Fact public void any_miss()                    { Assert.Null(SEARCH("bcdf", ANY("aeiou"))); }
    @Fact public void notany_consonant()            { Assert.Equal(slice(0, 1), SEARCH("hello", NOTANY("aeiou"))); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void span_abc()                    { Assert.Equal(slice(0, 6), SEARCH("aabbcc!", SPAN("abc"))); }
    @Fact public void span_miss()                   { Assert.Null(SEARCH("xyz", SPAN("abc"))); }
    @Fact public void break_at_bang()               { Assert.Equal(slice(0, 5), SEARCH("hello!", BREAK("!"))); }
    @Fact public void nspan_zero_match()            { Assert.Equal(slice(0, 0), SEARCH("xyz", NSPAN("abc"))); }
    @Fact public void nspan_some_match()            { Assert.Equal(slice(0, 3), SEARCH("aabc", NSPAN("ab"))); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void pos_0()                       { Assert.Equal(slice(0, 0), SEARCH("hello", POS(0))); }
    @Fact public void rpos_0()                      { Assert.Equal(slice(5, 5), SEARCH("hello", RPOS(0))); }
    @Fact public void len_3()                       { Assert.Equal(slice(0, 3), SEARCH("hello", LEN(3))); }
    @Fact public void tab_3()                       { Assert.Equal(slice(0, 3), SEARCH("hello", TAB(3))); }
    @Fact public void rtab_2()                      { Assert.Equal(slice(0, 3), SEARCH("hello", RTAB(2))); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void arb_full_string()             { var arb_full = Σ(POS(0), ARB(), RPOS(0)); Assert.Equal(slice(0, 5), SEARCH("hello", arb_full)); }
    @Fact public void arbno_a_in_aaaa()             { var p_a = σ("a"); var arb_no = Σ(POS(0), ARBNO(p_a), RPOS(0)); Assert.Equal(slice(0, 4), SEARCH("aaaa", arb_no)); }
    @Fact public void arbno_a_in_empty()            { var p_a = σ("a"); var arb_no = Σ(POS(0), ARBNO(p_a), RPOS(0)); Assert.Equal(slice(0, 0), SEARCH("", arb_no)); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void bal_simple()                  { Assert.Equal(slice(0, 5), SEARCH("(abc)",   BAL())); }
    @Fact public void bal_nested()                  { Assert.Equal(slice(0, 7), SEARCH("(a(b)c)", BAL())); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void concat()                      { var cat = σ("hel").Σ(σ("lo")); Assert.Equal(slice(0, 5), SEARCH("hello", cat)); }
    @Fact public void alt_cat()                     { var alt = σ("cat").Π(σ("dog")); Assert.Equal(slice(4, 7), SEARCH("the cat", alt)); }
    @Fact public void alt_dog()                     { var alt = σ("cat").Π(σ("dog")); Assert.Equal(slice(4, 7), SEARCH("the dog", alt)); }
    @Fact public void alt_none()                    { var alt = σ("cat").Π(σ("dog")); Assert.Null(SEARCH("the fox", alt)); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void sigma_concat()                { var big_cat = Σ(σ("h"), σ("e"), σ("l"), σ("lo")); Assert.Equal(slice(0, 5), SEARCH("hello", big_cat)); }
    @Fact public void pi_alt()                      { var big_alt = Π(σ("x"), σ("y"), σ("z")); Assert.Equal(slice(0, 1), SEARCH("y", big_alt)); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void optional_present()            { var opt = Σ(POS(0), σ("x").π(), σ("y"), RPOS(0)); Assert.Equal(slice(0, 2), SEARCH("xy", opt)); }
    @Fact public void optional_absent()             { var opt = Σ(POS(0), σ("x").π(), σ("y"), RPOS(0)); Assert.Equal(slice(0, 1), SEARCH("y", opt)); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void match_anchored()              { Assert.Equal(slice(0, 5), MATCH("hello world", σ("hello"))); }
    @Fact public void match_fails_mid()             { Assert.Null(MATCH("world hello", σ("hello"))); }
    @Fact public void fullmatch_exact()             { Assert.Equal(slice(0, 5), FULLMATCH("hello", σ("hello"))); }
    @Fact public void fullmatch_fails_short()       { Assert.Null(FULLMATCH("hello!", σ("hello"))); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void in_found()                    { var p = σ("hi"); Assert.NotNull(SEARCH("say hi", p)); } // Python: "say hi" in p
    @Fact public void in_not_found()                { var p = σ("hi"); Assert.Null(SEARCH("bye", p)); }        // Python: "bye" not in p
    @Fact public void eq_returns_slice()            { var p = σ("hi"); Assert.Equal(slice(4, 6), SEARCH("say hi", p)); } // Python: p == "say hi"
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void conditional_assignment()      { var p_cond = SPAN("abc").Δ(v -> result = v); SEARCH("aabbcc!", p_cond); Assert.Equal("aabbcc", result); }
    @Fact public void immediate_assignment()        { var p_imm = SPAN("abc").δ(v -> imm_result = v); SEARCH("aabbcc!", p_imm); Assert.Equal("aabbcc", imm_result); }
    @Fact public void rem_captures_tail()           { var p_rem = Σ(σ("hel"), REM().Δ(v -> tail = v)); SEARCH("hello world", p_rem); Assert.Equal("lo world", tail); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void zeta_deferred_arbno() {
        var ab = σ("a").Π(σ("b"));
        var p_zeta = Σ(POS(0), ARBNO(ζ(() -> ab)), RPOS(0));
        Assert.Equal(slice(0, 4), SEARCH("aabb", p_zeta));
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void fence_matches_a()             { var p_fence = Σ(POS(0), FENCE(σ("a").Π(σ("b"))), RPOS(0)); Assert.Equal(slice(0, 1), SEARCH("a", p_fence)); }
    @Fact public void fence_matches_b()             { var p_fence = Σ(POS(0), FENCE(σ("a").Π(σ("b"))), RPOS(0)); Assert.Equal(slice(0, 1), SEARCH("b", p_fence)); }
    @Fact public void fence_miss()                  { var p_fence = Σ(POS(0), FENCE(σ("a").Π(σ("b"))), RPOS(0)); Assert.Null(SEARCH("c", p_fence)); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final List<Supplier<PATTERN>> make = List.of(
        () -> Σ(POS(0), TAB(5)),  () -> Σ(POS(0), TAB(() -> 5)),
        () -> Σ(POS(0), RTAB(5)), () -> Σ(POS(0), RTAB(() -> 5)),
        () -> POS(5),             () -> RPOS(5)
    );
    @Theory
        @InlineData("0")
        @InlineData("1")
        @InlineData("2")
        @InlineData("3")
        @InlineData("4")
        @InlineData("5")
        public void position_past_end_fails(int i) { Assert.Null(SEARCH("abcd", make.get(i).get())); }
    @Fact public void search_last_cursor_is_length() { Assert.Equal(slice(4, 4), SEARCH("abcd", RPOS(0))); }
}
