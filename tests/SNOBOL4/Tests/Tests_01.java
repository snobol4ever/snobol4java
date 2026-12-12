// Tests_01.java — identifiers, real numbers, BEADS, BAL, ARB
package SNOBOL4.Tests;
import java.util.List;
import java.util.function.Consumer;
import static SNOBOL4.S4.*;
public class Tests_01 extends TestBase {
    static final StringBuilder _output = new StringBuilder();
    static final Consumer<String> OUTPUT = v -> _output.append(v).append('·');
    static String whole = "", fract = "", exp = "";
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN identifier         = Σ(POS(0), ANY(UCASE + LCASE), FENCE(Π(SPAN("." + DIGITS + UCASE + "_" + LCASE), ε())), RPOS(0));
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN real_number        = Σ( POS(0)
                                               , Π( Σ( SPAN(DIGITS).δ(v -> whole = v)
                                                     , Π(Σ(σ("."), FENCE(Π(SPAN(DIGITS), ε())).δ(v -> fract = v)), ε())
                                                     , Π(σ("E"), σ("e"))
                                                     , Π(σ("+"), σ("-"), ε())
                                                     , SPAN(DIGITS).δ(v -> exp = v)
                                                     )
                                                  , Σ( SPAN(DIGITS).δ(v -> whole = v)
                                                     , σ(".")
                                                     , FENCE(Π(SPAN(DIGITS), ε())).δ(v -> fract = v)
                                                     )
                                                  )
                                               , RPOS(0)
                                               );
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN test_one           = Σ( POS(0).δ(OUTPUT)
                                               , Π(σ("B"), σ("F"), σ("L"), σ("R")).δ(OUTPUT)
                                               , Π(σ("E"), σ("EA")).δ(OUTPUT)
                                               , Π(σ("D"), σ("DS")).δ(OUTPUT)
                                               , RPOS(0).δ(OUTPUT)
                                               );
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN Bal                = Σ(POS(0), BAL().δ(OUTPUT), RPOS(0));
    static final PATTERN Arb                = Σ(POS(0), ARB().δ(OUTPUT), RPOS(0));
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static String Output(String subject, PATTERN p) { _output.setLength(0); FULLMATCH(subject, p); return _output.toString(); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData("Id_99")
        @InlineData("A")
        @InlineData("Z")
        @InlineData("abc")
        @InlineData("X1")
        @InlineData("a.b")
        @InlineData("A_B_C")
        public void identifier_matches(String s) { AssertMatch(s, identifier); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData("")
        @InlineData("9abc")
        @InlineData("_abc")
        @InlineData("a b")
        public void identifier_no_match(String s) { AssertNoMatch(s, identifier); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData("12.99E+3")
        @InlineData("1.0E0")
        @InlineData("0.5E-10")
        @InlineData("99.E+1")
        @InlineData("3.14")
        @InlineData("0.0")
        @InlineData("100.001")
        public void real_number_matches(String s) { AssertMatch(s, real_number); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData("")
        @InlineData("abc")
        @InlineData("1")
        @InlineData(".5")
        @InlineData("1.2.3")
        public void real_number_no_match(String s) { AssertNoMatch(s, real_number); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData({"12.99E+3", "12", "99", "3"})
        @InlineData({"1.0E0", "1", "0", "0"})
        @InlineData({"0.5E-10", "0", "5", "10"})
        @InlineData({"99.E+1", "99", "", "1"})
        @InlineData({"3.14", "3", "14", ""})
        @InlineData({"100.001", "100", "001", ""})
        public void real_number_captures(String s, String w, String f, String e) {
            whole = fract = exp = "";
            AssertMatch(s, real_number);
            Assert.Equal(List.of(w, f, e), List.of(whole, fract, exp));
        }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData("BED")
        @InlineData("FED")
        @InlineData("LED")
        @InlineData("RED")
        @InlineData("BEAD")
        @InlineData("FEAD")
        @InlineData("LEAD")
        @InlineData("READ")
        @InlineData("BEDS")
        @InlineData("FEDS")
        @InlineData("LEDS")
        @InlineData("REDS")
        @InlineData("BEADS")
        @InlineData("FEADS")
        @InlineData("LEADS")
        @InlineData("READS")
        public void test_one_matches(String word) { AssertMatch(word, test_one); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData("BID")
        @InlineData("BREAD")
        @InlineData("ED")
        @InlineData("BEDSS")
        @InlineData("")
        public void test_one_no_match(String word) { AssertNoMatch(word, test_one); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData({"BEADS", "·B·E·EA·D·DS··"})
        @InlineData({"RED", "·R·E·D··"})
        @InlineData({"BID", "·B·"})
        public void test_one_output(String word, String expected) { Assert.Equal(expected, Output(word, test_one)); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData("(A+B)")
        @InlineData("A+B()")
        @InlineData("A()+B")
        @InlineData("X")
        @InlineData("XYZ")
        @InlineData("A(B*C) (E/F)G+H")
        @InlineData("( (A+ ( B*C) ) +D)")
        @InlineData("(0+(1*9))")
        @InlineData("((A+(B*C))+D)")
        public void bal_matches(String expr) { AssertMatch(expr, Bal); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData("")
        @InlineData(")A+B(")
        @InlineData("A+B)")
        @InlineData("(A+B")
        @InlineData("A+B())")
        @InlineData("((A+B)")
        public void bal_no_match(String expr) { AssertNoMatch(expr, Bal); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData({"(A+B)", "(A+B)·"})
        @InlineData({"A()+B", "A·A()·A()+·A()+B·"})
        @InlineData({"XYZ", "X·XY·XYZ·"})
        public void bal_output(String expr, String expected) { Assert.Equal(expected, Output(expr, Bal)); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData("")
        @InlineData("$")
        @InlineData("$$")
        @InlineData("$$$")
        @InlineData("hello")
        @InlineData("1 2 3")
        public void arb_matches(String s) { AssertMatch(s, Arb); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData({"", "·"})
        @InlineData({"$$$", "·$·$$·$$$·"})
        public void arb_output(String s, String expected) { Assert.Equal(expected, Output(s, Arb)); }
}
