// Tests_Primitives.java — counter and value stacks, ζ recursion, Φ φ regex, deferred arguments, common idioms
package SNOBOL4.Tests;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static SNOBOL4.S4.*;
public class Tests_Primitives extends TestBase {
    static String word = "", num = "", n = "", a = "", b = "", rw = "", rn = "", ctag = "", found = "", w = "", chunk = "";
    static String pre = "", suf = "", body = "", tail = "", tok = "", k = "", v = "", first = "", rest = "";
    static String kw = "", ch = "", ex = "", cs = "", dlm = "";
    static int pos, r, len, t, rt;
    static List<Object> tree = null;
    static final Map<String, String> groups = new HashMap<>();
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN pr_nStack          = Σ(POS(0), nPush(), σ("a"), nInc(), σ("b"), nInc(), σ("c"), nInc(), nPop(), RPOS(0));
    static final PATTERN pr_nStackAlt       = Σ( POS(0)
                                               , nPush()
                                               , Π(Σ(σ("x"), nInc()), Σ(σ("a"), nInc()))
                                               , Π(Σ(σ("y"), nInc()), Σ(σ("b"), nInc()))
                                               , Π(Σ(σ("z"), nInc()), Σ(σ("c"), nInc()))
                                               , Reduce("Test")
                                               , nPop()
                                               , RPOS(0)
                                               );
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN pr_ShiftTag        = Σ(POS(0), SPAN(ALPHA).Δ(x -> word = x), Shift("Word"), Pop(p -> tree = p), RPOS(0));
    static final PATTERN pr_ShiftValue      = Σ(POS(0), SPAN(DIGITS).Δ(x -> n = x), Shift("Int", () -> (Object) Integer.parseInt(n)), Pop(p -> tree = p), RPOS(0));
    static final PATTERN pr_ReducePair      = Σ( POS(0)
                                               , nPush()
                                               , SPAN(UCASE).Δ(x -> a = x), Shift("A"), nInc()
                                               , SPAN(LCASE).Δ(x -> b = x), Shift("B"), nInc()
                                               , Reduce("Pair")
                                               , nPop()
                                               , Pop(p -> tree = p)
                                               , RPOS(0)
                                               );
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN pr_Atom            = Π( ANY(ALPHA)
                                               , Σ(σ("("), ζ(() -> Tests_Primitives.pr_Expr), σ(")"))
                                               );
    static final PATTERN pr_Expr            = Σ(pr_Atom, ARBNO(Σ(Π(σ("+"), σ("-")), pr_Atom)));
    static final PATTERN pr_Expression      = Σ(POS(0), pr_Expr, RPOS(0));
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN pr_ΦDigits         = Σ(POS(0), Φ("\\d+", (g, x) -> groups.put(g, x)), RPOS(0));
    static final PATTERN pr_ΦGroups         = Σ(POS(0), Φ("(?<word>[a-z]+)(?<num>\\d+)", (g, x) -> { if (g.equals("word")) word = x; if (g.equals("num")) num = x; }));
    static final PATTERN pr_φNope           = Σ(POS(0), φ("(?<ctag>[a-z]+)", (g, x) -> ctag = x), σ("NOPE"), RPOS(0));
    static final PATTERN pr_φTag            = Σ(POS(0), φ("(?<ctag>[a-z]+)", (g, x) -> ctag = x), RPOS(0));
    static final PATTERN pr_Percent         = Σ(POS(0), SPAN(ALPHA).Δ(x -> rw = x), SPAN(DIGITS).Δ(x -> rn = x), RPOS(0));
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN pr_σ               = Σ(POS(0), σ(() -> kw), RPOS(0));
    static final PATTERN pr_POS             = Σ(POS(() -> pos), SPAN(DIGITS).Δ(x -> found = x));
    static final PATTERN pr_RPOS            = Σ(POS(0), SPAN(ALPHA).Δ(x -> w = x), RPOS(() -> r));
    static final PATTERN pr_LEN             = Σ(POS(0), LEN(() -> len).Δ(x -> chunk = x), RPOS(0));
    static final PATTERN pr_TAB             = Σ(POS(0), TAB(() -> t).Δ(x -> pre = x), REM().Δ(x -> suf = x));
    static final PATTERN pr_RTAB            = Σ(POS(0), RTAB(() -> rt).Δ(x -> body = x), REM().Δ(x -> tail = x));
    static final PATTERN pr_ANY             = Σ(POS(0), ANY(() -> ch), RPOS(0));
    static final PATTERN pr_NOTANY          = Σ(POS(0), NOTANY(() -> ex), RPOS(0));
    static final PATTERN pr_SPAN            = Σ(POS(0), SPAN(() -> cs).Δ(x -> tok = x), RPOS(0));
    static final PATTERN pr_NSPAN           = Σ(POS(0), NSPAN(() -> cs).Δ(x -> tok = x), RPOS(0));
    static final PATTERN pr_BREAK           = Σ(POS(0), BREAK(() -> dlm).Δ(x -> k = x), σ(() -> dlm), REM().Δ(x -> v = x));
    static final PATTERN pr_BREAKX          = Σ(POS(0), BREAKX(() -> dlm).Δ(x -> first = x), σ(() -> dlm), REM().Δ(x -> rest = x));
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN pr_Identifier      = Σ(POS(0), ANY(ALPHA), NSPAN(ALNUM), RPOS(0));
    static final PATTERN pr_Real            = Σ(POS(0), ANY("+-").π(), SPAN(DIGITS), Σ(σ("."), NSPAN(DIGITS)).π(), RPOS(0));
    static final PATTERN pr_Arbno           = Σ(POS(0), ARBNO(σ("ab")), RPOS(0));
    static final PATTERN pr_Bal             = Σ(POS(0), BAL(), RPOS(0));
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void nStack_basic_counter() { AssertMatch("abc", pr_nStack); }
    @Fact public void nStack_with_alternation() { AssertMatch("abc", pr_nStackAlt); }
    @Fact public void Shift_tag_only_then_Pop() { tree = null; FULLMATCH("hello", pr_ShiftTag); Assert.Equal("Word", tree.get(0)); }
    @Fact public void Shift_with_value_expression() { tree = null; FULLMATCH("42", pr_ShiftValue); Assert.Equal("Int", tree.get(0)); Assert.Equal(42, tree.get(1)); }
    @Fact public void Reduce_wraps_two_children() { tree = null; FULLMATCH("HELLOworld", pr_ReducePair); Assert.Equal("Pair", tree.get(0)); Assert.Equal(2, tree.size() - 1); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData("a")
        @InlineData("a+b")
        @InlineData("(a+b)")
        @InlineData("a+(b+c)")
        public void ζ_func_simple_recursion_matches(String s) { AssertMatch(s, pr_Expression); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void ζ_func_no_match_on_bare_operator() { AssertNoMatch("1+", pr_Expression); }
    @Fact public void Φ_matches_digits() { AssertMatch("123", pr_ΦDigits); }
    @Fact public void Φ_no_match_alpha() { AssertNoMatch("abc", pr_ΦDigits); }
    @Fact public void Φ_named_groups_written_immediately() { word = num = ""; SEARCH("hello42", pr_ΦGroups); Assert.Equal(List.of("hello", "42"), List.of(word, num)); }
    @Fact public void φ_silent_on_failure() { ctag = "before"; FULLMATCH("abc123", pr_φNope); Assert.Equal("before", ctag); }
    @Fact public void φ_fires_on_success() { ctag = "before"; FULLMATCH("abc", pr_φTag); Assert.Equal("abc", ctag); }
    @Fact public void percent_operator_captures_on_success() { rw = rn = ""; FULLMATCH("hello42", pr_Percent); Assert.Equal(List.of("hello", "42"), List.of(rw, rn)); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void σ_deferred_reads_variable_at_match_time() {
        kw = "hello";
        AssertMatch("hello", pr_σ);
        AssertNoMatch("world", pr_σ);
        kw = "world";
        AssertMatch("world", pr_σ);
        AssertNoMatch("hello", pr_σ);
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void POS_deferred() { pos = 2; found = ""; SEARCH("ab42cd", pr_POS); Assert.Equal("42", found); }
    @Fact public void RPOS_deferred() { r = 0; AssertMatch("hello", pr_RPOS); r = 3; AssertNoMatch("hello", pr_RPOS); }
    @Fact public void LEN_deferred() { len = 3; AssertMatch("abc", pr_LEN); Assert.Equal("abc", chunk); AssertNoMatch("ab", pr_LEN); len = 2; AssertMatch("ab", pr_LEN); }
    @Fact public void TAB_deferred() { t = 3; FULLMATCH("abcdef", pr_TAB); Assert.Equal(List.of("abc", "def"), List.of(pre, suf)); }
    @Fact public void RTAB_deferred() { rt = 2; FULLMATCH("abcdef", pr_RTAB); Assert.Equal(List.of("abcd", "ef"), List.of(body, tail)); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData({"a", "true"})
        @InlineData({"b", "false"})
        public void ANY_deferred(String subject, boolean shouldMatch) { ch = "aeiou"; Assert.Equal(shouldMatch, FULLMATCH(subject, pr_ANY) != null); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData({"b", "true"})
        @InlineData({"a", "false"})
        public void NOTANY_deferred(String subject, boolean shouldMatch) { ex = "aeiou"; Assert.Equal(shouldMatch, FULLMATCH(subject, pr_NOTANY) != null); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void SPAN_deferred() {
        cs = DIGITS;
        AssertMatch("123", pr_SPAN);
        AssertNoMatch("abc", pr_SPAN);
        cs = ALPHA;
        AssertMatch("abc", pr_SPAN);
        AssertNoMatch("123", pr_SPAN);
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void NSPAN_deferred_accepts_empty() { cs = DIGITS; AssertMatch("123", pr_NSPAN); AssertMatch("", pr_NSPAN); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void BREAK_deferred() {
        dlm = ":";
        SEARCH("name:val", pr_BREAK);
        Assert.Equal(List.of("name", "val"), List.of(k, v));
        dlm = "=";
        SEARCH("x=42", pr_BREAK);
        Assert.Equal(List.of("x", "42"), List.of(k, v));
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void BREAKX_deferred() { dlm = ","; SEARCH("a,b,c", pr_BREAKX); Assert.Equal(List.of("a", "b,c"), List.of(first, rest)); }
    @Fact public void identifier_matches() { AssertMatch("Hello42", pr_Identifier); }
    @Fact public void identifier_no_match_leading_digit() { AssertNoMatch("1bad", pr_Identifier); }
    @Fact public void real_number_matches() { AssertMatch("+3.14", pr_Real); }
    @Fact public void ARBNO_repeating_literal() { AssertMatch("ababab", pr_Arbno); }
    @Fact public void BAL_balanced_expression() { AssertMatch("(a+b)", pr_Bal); }
}
