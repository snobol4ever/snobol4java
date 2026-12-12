// Tests_Env.java — conditional and immediate captures into the caller's variables
//
// C# lambdas assign locals; Java lambdas cannot, so each local is a one-element array.
package SNOBOL4.Tests;
import static SNOBOL4.S4.*;
public class Tests_Env extends TestBase {
    @Fact public void conditional_fires_on_match() { String[] word = { "" }; FULLMATCH("hello", Σ(POS(0), SPAN(ALPHA).Δ(v -> word[0] = v), RPOS(0))); Assert.Equal("hello", word[0]); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void conditional_silent_on_failure() {
        String[] word = { "before" };
        FULLMATCH("hello", Σ(POS(0), SPAN(ALPHA).Δ(v -> word[0] = v), σ("NOPE"), RPOS(0)));
        Assert.Equal("before", word[0]);
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void conditional_captures_winning_branch() {
        String[] tok = { "" };
        var p = Σ(POS(0), Π(SPAN(DIGITS).Δ(v -> tok[0] = v), SPAN(ALPHA).Δ(v -> tok[0] = v)), RPOS(0));
        FULLMATCH("hello", p);
        Assert.Equal("hello", tok[0]);
        FULLMATCH("123", p);
        Assert.Equal("123", tok[0]);
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void immediate_fires_even_if_outer_fails() {
        String[] seen = { "" };
        FULLMATCH("hello", Σ(POS(0), SPAN(ALPHA).δ(v -> seen[0] = v), σ("NOPE"), RPOS(0)));
        Assert.Equal("hello", seen[0]);
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void immediate_fires_on_match() { String[] seen = { "" }; FULLMATCH("hello", Σ(POS(0), SPAN(ALPHA).δ(v -> seen[0] = v), RPOS(0))); Assert.Equal("hello", seen[0]); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void lambda_guard_accepts_correct_length() {
        String[] tok = { "" };
        var p = Σ(POS(0), SPAN(ALPHA).δ(v -> tok[0] = v), Λ(() -> tok[0].length() == 4), RPOS(0));
        AssertMatch("four", p);
        AssertNoMatch("hi", p);
        AssertNoMatch("hello", p);
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void NSPAN_accepts_zero_length() { String[] tok = { "X" }; var p = Σ(POS(0), NSPAN(DIGITS).Δ(v -> tok[0] = v), RPOS(0)); AssertMatch("", p); Assert.Equal("", tok[0]); }
    @Fact public void NSPAN_accepts_nonzero_length() { String[] tok = { "" }; var p = Σ(POS(0), NSPAN(DIGITS).Δ(v -> tok[0] = v), RPOS(0)); AssertMatch("42", p); Assert.Equal("42", tok[0]); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void multiple_captures_all_fire() {
        String[] k = { "" }, v = { "" };
        var p = Σ(POS(0), BREAK("=").Δ(x -> k[0] = x), σ("="), REM().Δ(x -> v[0] = x));
        SEARCH("key=value", p);
        Assert.Equal("key", k[0]);
        Assert.Equal("value", v[0]);
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void theta_conditional_cursor_capture() { int[] pos = { -1 }; var p = Σ(POS(0), SPAN(ALPHA), θ(n -> pos[0] = n), RPOS(0)); FULLMATCH("hello", p); Assert.Equal(5, pos[0]); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void Theta_immediate_cursor_capture() {
        int[] pos = { -1 };
        var p = Σ(POS(0), SPAN(ALPHA), Θ(n -> pos[0] = n), σ("NOPE"), RPOS(0));
        FULLMATCH("hello", p);
        Assert.Equal(5, pos[0]);
    }
}
