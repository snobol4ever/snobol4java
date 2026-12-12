// Tests_Porter.java — the Porter stemmer as SNOBOL4 patterns, checked against the 23531-word reference corpus
package SNOBOL4.Tests;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import static SNOBOL4.S4.*;
public class Tests_Porter extends TestBase {
    static final String VOWELS = "aeiou";
    static String _stem = "";
    static String _target = null;
/*--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static boolean cons(int i) { char c = _stem.charAt(i); if (VOWELS.indexOf(c) >= 0) return false; if (c != 'y') return true; return i == 0 || !cons(i - 1); }
    static boolean vowelinstem() { for (int i = 0; i < _stem.length(); i++) if (!cons(i)) return true; return false; }
    static boolean doublec(int j) { return j >= 1 && _stem.charAt(j) == _stem.charAt(j - 1) && cons(j); }
    static boolean cvc(int i) { return i >= 2 && cons(i) && !cons(i - 1) && cons(i - 2) && "wxy".indexOf(_stem.charAt(i)) < 0; }
/*--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static int m() {
        int L = _stem.length(), i = 0, n = 0;
        while (i < L && cons(i)) i++;
        while (i < L) {
            while (i < L && !cons(i)) i++;
            if (i == L) return n;
            n++;
            while (i < L && cons(i)) i++;
        }
        return n;
    }
/*--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static int m_of(String s) { var save = _stem; _stem = s; var r = m(); _stem = save; return r; }
/*--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN g_vis          = Λ(Tests_Porter::vowelinstem);
    static final PATTERN g_m_gt_0       = Λ(() -> m() > 0);
    static final PATTERN g_m_gt_1       = Λ(() -> m() > 1);
    static final PATTERN g_m_eq_1       = Λ(() -> m() == 1);
    static final PATTERN g_not_cvc_last = Λ(() -> !cvc(_stem.length() - 1));
    static final PATTERN g_stem_not_m   = Λ(() -> _stem.charAt(_stem.length() - 1) != 'm');
    static final PATTERN g_stem_last_st = Λ(() -> "st".indexOf(_stem.charAt(_stem.length() - 1)) >= 0);
    static final PATTERN g_m_ll_gt_1    = Λ(() -> m_of(_stem + "ll") > 1);
    static PATTERN target(String t) { return λ(() -> _target = t); }
/*--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN a_s1_P         = Σ(RTAB(2), Π(σ("at"), σ("bl"), σ("iz")), RPOS(0));
    static void a_s1ab_cleanup() {
        int L = _stem.length();
        if (SEARCH(_stem, a_s1_P) != null) _target = "e";
        else if (doublec(L - 1) && "lsz".indexOf(_stem.charAt(L - 1)) < 0) { _stem = _stem.substring(0, _stem.length() - 1); _target = ""; }
        else if (m() == 1 && cvc(L - 1)) _target = "e";
        else _target = "";
    }
/*--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN p1a             = Σ( POS(0)
                                           , Π( Σ(RTAB(4).δ(v -> _stem = v), σ("sses"), target("ss"))
                                              , Σ(RTAB(3).δ(v -> _stem = v), σ("ies"), target("i"))
                                              , Σ(RTAB(2).δ(v -> _stem = v), σ("ss"), target("ss"))
                                              , Σ(RTAB(1).δ(v -> _stem = v), σ("s"), target(""))
                                              )
                                           , RPOS(0)
                                           );
/*--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN p1b             = Σ( POS(0)
                                           , Π( Σ(RTAB(3).δ(v -> _stem = v), σ("eed"), Π(Σ(g_m_gt_0, target("ee")), ε()))
                                              , Σ(RTAB(2).δ(v -> _stem = v), σ("ed"), g_vis, λ(Tests_Porter::a_s1ab_cleanup))
                                              , Σ(RTAB(3).δ(v -> _stem = v), σ("ing"), g_vis, λ(Tests_Porter::a_s1ab_cleanup))
                                              )
                                           , RPOS(0)
                                           );
/*--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN p1c             = Σ( POS(0)
                                           , Σ(RTAB(1).δ(v -> _stem = v), σ("y"), g_vis, target("i"))
                                           , RPOS(0)
                                           );
/*--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN p2              = Σ( POS(0)
                                           , Π( Σ(RTAB(7).δ(v -> _stem = v), σ("ational"), g_m_gt_0, target("ate"))
                                              , Σ(RTAB(6).δ(v -> _stem = v), σ("tional"), g_m_gt_0, target("tion"))
                                              , Σ(RTAB(4).δ(v -> _stem = v), σ("enci"), g_m_gt_0, target("ence"))
                                              , Σ(RTAB(4).δ(v -> _stem = v), σ("anci"), g_m_gt_0, target("ance"))
                                              , Σ(RTAB(4).δ(v -> _stem = v), σ("izer"), g_m_gt_0, target("ize"))
                                              , Σ(RTAB(3).δ(v -> _stem = v), σ("bli"), g_m_gt_0, target("ble"))
                                              , Σ(RTAB(4).δ(v -> _stem = v), σ("alli"), g_m_gt_0, target("al"))
                                              , Σ(RTAB(5).δ(v -> _stem = v), σ("entli"), g_m_gt_0, target("ent"))
                                              , Σ(RTAB(3).δ(v -> _stem = v), σ("eli"), g_m_gt_0, target("e"))
                                              , Σ(RTAB(5).δ(v -> _stem = v), σ("ousli"), g_m_gt_0, target("ous"))
                                              , Σ(RTAB(7).δ(v -> _stem = v), σ("ization"), g_m_gt_0, target("ize"))
                                              , Σ(RTAB(5).δ(v -> _stem = v), σ("ation"), g_m_gt_0, target("ate"))
                                              , Σ(RTAB(4).δ(v -> _stem = v), σ("ator"), g_m_gt_0, target("ate"))
                                              , Σ(RTAB(5).δ(v -> _stem = v), σ("alism"), g_m_gt_0, target("al"))
                                              , Σ(RTAB(7).δ(v -> _stem = v), σ("iveness"), g_m_gt_0, target("ive"))
                                              , Σ(RTAB(7).δ(v -> _stem = v), σ("fulness"), g_m_gt_0, target("ful"))
                                              , Σ(RTAB(7).δ(v -> _stem = v), σ("ousness"), g_m_gt_0, target("ous"))
                                              , Σ(RTAB(5).δ(v -> _stem = v), σ("aliti"), g_m_gt_0, target("al"))
                                              , Σ(RTAB(5).δ(v -> _stem = v), σ("iviti"), g_m_gt_0, target("ive"))
                                              , Σ(RTAB(6).δ(v -> _stem = v), σ("biliti"), g_m_gt_0, target("ble"))
                                              , Σ(RTAB(4).δ(v -> _stem = v), σ("logi"), g_m_gt_0, target("log"))
                                              )
                                           , RPOS(0)
                                           );
/*--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN p3              = Σ( POS(0)
                                           , Π( Σ(RTAB(5).δ(v -> _stem = v), σ("icate"), g_m_gt_0, target("ic"))
                                              , Σ(RTAB(5).δ(v -> _stem = v), σ("ative"), g_m_gt_0, target(""))
                                              , Σ(RTAB(5).δ(v -> _stem = v), σ("alize"), g_m_gt_0, target("al"))
                                              , Σ(RTAB(5).δ(v -> _stem = v), σ("iciti"), g_m_gt_0, target("ic"))
                                              , Σ(RTAB(4).δ(v -> _stem = v), σ("ical"), g_m_gt_0, target("ic"))
                                              , Σ(RTAB(3).δ(v -> _stem = v), σ("ful"), g_m_gt_0, target(""))
                                              , Σ(RTAB(4).δ(v -> _stem = v), σ("ness"), g_m_gt_0, target(""))
                                              )
                                           , RPOS(0)
                                           );
/*--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN p4              = Σ( POS(0)
                                           , Π( Σ(RTAB(2).δ(v -> _stem = v), σ("al"), g_m_gt_1, target(""))
                                              , Σ(RTAB(4).δ(v -> _stem = v), σ("ance"), g_m_gt_1, target(""))
                                              , Σ(RTAB(4).δ(v -> _stem = v), σ("ence"), g_m_gt_1, target(""))
                                              , Σ(RTAB(2).δ(v -> _stem = v), σ("er"), g_m_gt_1, target(""))
                                              , Σ(RTAB(2).δ(v -> _stem = v), σ("ic"), g_m_gt_1, target(""))
                                              , Σ(RTAB(4).δ(v -> _stem = v), σ("able"), g_m_gt_1, target(""))
                                              , Σ(RTAB(4).δ(v -> _stem = v), σ("ible"), g_m_gt_1, target(""))
                                              , Σ(RTAB(3).δ(v -> _stem = v), σ("ant"), g_m_gt_1, target(""))
                                              , Σ(RTAB(5).δ(v -> _stem = v), σ("ement"), g_m_gt_1, target(""))
                                              , Σ(RTAB(4).δ(v -> _stem = v), σ("ment"), g_m_gt_1, target(""))
                                              , Σ(RTAB(3).δ(v -> _stem = v), σ("ent"), g_m_gt_1, g_stem_not_m, target(""))
                                              , Σ(RTAB(3).δ(v -> _stem = v), σ("ion"), g_m_gt_1, g_stem_last_st, target(""))
                                              , Σ(RTAB(2).δ(v -> _stem = v), σ("ou"), g_m_gt_1, target(""))
                                              , Σ(RTAB(3).δ(v -> _stem = v), σ("ism"), g_m_gt_1, target(""))
                                              , Σ(RTAB(3).δ(v -> _stem = v), σ("ate"), g_m_gt_1, target(""))
                                              , Σ(RTAB(3).δ(v -> _stem = v), σ("iti"), g_m_gt_1, target(""))
                                              , Σ(RTAB(3).δ(v -> _stem = v), σ("ous"), g_m_gt_1, target(""))
                                              , Σ(RTAB(3).δ(v -> _stem = v), σ("ive"), g_m_gt_1, target(""))
                                              , Σ(RTAB(3).δ(v -> _stem = v), σ("ize"), g_m_gt_1, target(""))
                                              )
                                           , RPOS(0)
                                           );
/*--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN p5a             = Σ( POS(0)
                                           , Σ( RTAB(1).δ(v -> _stem = v), σ("e")
                                              , Π( g_m_gt_1
                                                 , Σ(g_m_eq_1, g_not_cvc_last)
                                                 )
                                              , target("")
                                              )
                                           , RPOS(0)
                                           );
/*--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN p5b             = Σ( POS(0)
                                           , Σ(RTAB(2).δ(v -> _stem = v), σ("ll"), g_m_ll_gt_1, target("l"))
                                           , RPOS(0)
                                           );
/*--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN[] steps        = { p1a, p1b, p1c, p2, p3, p4, p5a, p5b };
    static String stemmer(String token) {
        if (token.length() <= 2) return token;
        token = token.toLowerCase(java.util.Locale.ROOT);
        for (var p : steps) { _target = null; if (SEARCH(token, p) != null && _target != null) token = _stem + _target; }
        return token;
    }
/*--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData({"tr", "0"})
        @InlineData({"ee", "0"})
        @InlineData({"tree", "0"})
        @InlineData({"y", "0"})
        @InlineData({"by", "0"})
        @InlineData({"trouble", "1"})
        @InlineData({"oats", "1"})
        @InlineData({"trees", "1"})
        @InlineData({"ivy", "1"})
        @InlineData({"troubles", "2"})
        @InlineData({"private", "2"})
        @InlineData({"oaten", "2"})
        @InlineData({"orrery", "2"})
        public void measure(String s, int expected) { Assert.Equal(expected, m_of(s)); }
/*--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData({"caresses", "caress"})
        @InlineData({"ponies", "poni"})
        @InlineData({"cats", "cat"})
        @InlineData({"feed", "feed"})
        @InlineData({"agreed", "agre"})
        @InlineData({"plastered", "plaster"})
        @InlineData({"motoring", "motor"})
        @InlineData({"sing", "sing"})
        @InlineData({"hopping", "hop"})
        @InlineData({"falling", "fall"})
        @InlineData({"filing", "file"})
        @InlineData({"happy", "happi"})
        @InlineData({"relational", "relat"})
        @InlineData({"adjustment", "adjust"})
        @InlineData({"abandoned", "abandon"})
        @InlineData({"abandonment", "abandon"})
        @InlineData({"absorbency", "absorb"})
        @InlineData({"absorbent", "absorb"})
        @InlineData({"marketing", "market"})
        @InlineData({"markets", "market"})
        @InlineData({"university", "univers"})
        @InlineData({"universe", "univers"})
        @InlineData({"volume", "volum"})
        @InlineData({"volumes", "volum"})
        @InlineData({"running", "run"})
        @InlineData({"taxing", "tax"})
        @InlineData({"hopeful", "hope"})
        @InlineData({"goodness", "good"})
        @InlineData({"troubled", "troubl"})
        @InlineData({"electrically", "electr"})
        @InlineData({"aged", "ag"})
        @InlineData({"aweary", "aweari"})
        @InlineData({"baying", "bai"})
        @InlineData({"beds", "bed"})
        @InlineData({"a", "a"})
        @InlineData({"by", "by"})
        public void spot_check(String word, String expected) { Assert.Equal(expected, stemmer(word)); }
/*--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void corpus_all_23531_words() throws Exception {
        var words = Files.readAllLines(Path.of("porter_voc.txt"));
        var expected = Files.readAllLines(Path.of("porter_output.txt"));
        Assert.Equal(words.size(), expected.size());
        var failures = new ArrayList<String>();
        for (int i = 0; i < words.size(); i++) { var got = stemmer(words.get(i)); if (!got.equals(expected.get(i))) failures.add("  [" + (i + 1) + "] \"" + words.get(i) + "\" → \"" + got + "\" (expected \"" + expected.get(i) + "\")"); }
        Assert.True(failures.size() == 0, failures.size() + " of " + words.size() + " stems incorrect:\n" + String.join("\n", failures.subList(0, Math.min(20, failures.size()))));
    }
/*--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void corpus_stats() throws Exception {
        var words = Files.readAllLines(Path.of("porter_voc.txt"));
        var expected = Files.readAllLines(Path.of("porter_output.txt"));
        Assert.Equal(23531, words.size());
        int differ = 0; for (int i = 0; i < Math.min(words.size(), expected.size()); i++) if (!words.get(i).equals(expected.get(i))) differ++;
        Assert.Equal(14402, differ);
    }
}
