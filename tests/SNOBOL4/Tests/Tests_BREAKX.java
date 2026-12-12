// Tests_BREAKX.java — BREAK yields once; BREAKX yields at every break char, stepping one past it on backtrack (CSNOBOL4 L_BRKX / L_BRKXF)
package SNOBOL4.Tests;
import java.util.ArrayList;
import java.util.List;
import static SNOBOL4.S4.*;
public class Tests_BREAKX extends TestBase {
    static String prefix = "", tok = "";
    record Result(Slice sl, int pos) { }
    record Collected(List<Result> results, int final_pos) { }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static Collected collect(PATTERN P, String subject, int start) { // drive P.γ() directly on a fresh frame
        Ϣ().clear();
        Ϣ().add(new SNOBOL(start, subject));
        var results = new ArrayList<Result>();
        for (var sl : P.γ()) results.add(new Result(sl, Ϣ(0).pos));
        return new Collected(results, Ϣ(0).pos);
    }
    static Collected collect_break (String subject, String chars) { return collect_break(subject, chars, 0); }
    static Collected collect_break (String subject, String chars, int start) { return collect(BREAK(chars),  subject, start); }
    static Collected collect_breakx(String subject, String chars) { return collect_breakx(subject, chars, 0); }
    static Collected collect_breakx(String subject, String chars, int start) { return collect(BREAKX(chars), subject, start); }
    static List<String> texts(String subject, List<Result> results) { return results.stream().map(r -> subject.substring(r.sl().start, r.sl().stop)).toList(); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void break_yields_once() { var results = collect_break("aXbXcXd", "X").results(); Assert.Single(results); }
    @Fact public void break_yields_correct_first_span() {
        var results = collect_break("aXbXcXd", "X").results();
        var sl = results.get(0).sl(); var pos = results.get(0).pos();
        Assert.Equal("a", "aXbXcXd".substring(sl.start, sl.stop));
        Assert.Equal(1, pos);
    }
    @Fact public void break_restores_pos_on_exhaustion() { var final_pos = collect_break("aXbXcXd", "X").final_pos(); Assert.Equal(0, final_pos); }
    @Fact public void break_fails_when_no_break_char() { var c = collect_break("abcdef", "X"); Assert.Empty(c.results()); Assert.Equal(6, c.final_pos()); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void breakx_yields_multiple() { var results = collect_breakx("aXbXcXd", "X").results(); Assert.Equal(3, results.size()); }
    @Fact public void breakx_yields_correct_spans() { var subject = "aXbXcXd"; var results = collect_breakx(subject, "X").results(); Assert.Equal(new String[] { "a", "b", "c" }, texts(subject, results)); }
    @Fact public void breakx_cursor_at_break_char_after_each_yield() {
        var results = collect_breakx("aXbXcXd", "X").results();
        Assert.Equal(new int[] { 1, 3, 5 }, results.stream().map(r -> r.pos()).toList());
    }
    @Fact public void breakx_restores_pos_on_exhaustion() { var final_pos = collect_breakx("aXbXcXd", "X").final_pos(); Assert.Equal(0, final_pos); }
    @Fact public void breakx_fails_when_no_break_char() { var c = collect_breakx("abcdef", "X"); Assert.Empty(c.results()); Assert.Equal(0, c.final_pos()); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void break_vs_breakx_yield_count() {
        var subject = "one,two,three,four";
        var break_results = collect_break(subject, ",").results();
        var breakx_results = collect_breakx(subject, ",").results();
        Assert.Single(break_results);
        Assert.Equal(3, breakx_results.size());
    }
    @Fact public void break_vs_breakx_spans() {
        var subject = "one,two,three,four";
        var break_results = collect_break(subject, ",").results();
        var breakx_results = collect_breakx(subject, ",").results();
        Assert.Equal(new String[] { "one" }, texts(subject, break_results));
        Assert.Equal(new String[] { "one", "two", "three" }, texts(subject, breakx_results));
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void breakx_break_char_at_start() { var subject = "XaXb"; var results = collect_breakx(subject, "X").results(); Assert.Equal(new String[] { "", "a" }, texts(subject, results)); }
    @Fact public void breakx_adjacent_break_chars() { var subject = "aXXb"; var results = collect_breakx(subject, "X").results(); Assert.Equal(new String[] { "a", "" }, texts(subject, results)); }
    @Fact public void breakx_break_char_at_end() { var subject = "abcX"; var results = collect_breakx(subject, "X").results(); Assert.Equal(new String[] { "abc" }, texts(subject, results)); }
    @Fact public void breakx_multiple_chars_in_break_set() { var subject = "aXbYcZd"; var results = collect_breakx(subject, "XYZ").results(); Assert.Equal(new String[] { "a", "b", "c" }, texts(subject, results)); }
    @Fact public void breakx_empty_subject() { var c = collect_breakx("", "X"); Assert.Empty(c.results()); Assert.Equal(0, c.final_pos()); }
    @Fact public void breakx_non_zero_start_pos() { var subject = "aXbXcXd"; var results = collect_breakx(subject, "X", 2).results(); Assert.Equal(new String[] { "b", "c" }, texts(subject, results)); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void breakx_in_search_finds_all_tokens() {
        var subject = "xSTRINGySTRINGzSTRING";
        var pat = Σ(BREAKX("S").Δ(v -> prefix = v), σ("STRING"));
        var matches = new ArrayList<String>();
        int pos = 0;
        while (true) {
            var sl = SEARCH(subject.substring(pos), pat);
            if (sl == null) break;
            matches.add(prefix);
            pos += sl.stop;
        }
        Assert.Equal(new String[] { "x", "y", "z" }, matches);
    }
    @Fact public void breakx_csv_tokeniser() {
        var subject = "alpha,beta,gamma,delta";
        var tokens = new ArrayList<String>();
        var pat = Σ(BREAKX(",").Δ(v -> tok = v), σ(","));
        int pos = 0;
        while (true) {
            var sl = SEARCH(subject.substring(pos), pat);
            if (sl == null) break;
            tokens.add(tok);
            pos += sl.stop;
        }
        tokens.add(subject.substring(pos));
        Assert.Equal(new String[] { "alpha", "beta", "gamma", "delta" }, tokens);
    }
}
