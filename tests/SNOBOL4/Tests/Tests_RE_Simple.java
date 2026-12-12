// Tests_RE_Simple.java — a regular-expression parser built with Shift and Reduce
package SNOBOL4.Tests;
import java.util.List;
import static SNOBOL4.S4.*;
public class Tests_RE_Simple extends TestBase {
    static String _tx = "";
    static List<Object> _tree = null;
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN re_Quantifier      = Π( Σ(σ("*"), Shift("*"))
                                               , Σ(σ("+"), Shift("+"))
                                               , Σ(σ("?"), Shift("?"))
                                               );
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN re_Item            = Π( Σ(σ("."), Shift("."))
                                               , Σ(σ("\\"), ANY(".\\" + "(|*+?)").Δ(v -> _tx = v), Shift("σ", () -> (Object) _tx))
                                               , Σ(ANY(ALPHA + DIGITS)            .Δ(v -> _tx = v), Shift("σ", () -> (Object) _tx))
                                               , Σ(σ("("), ζ(() -> Tests_RE_Simple.re_Expression), σ(")"))
                                               );
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN re_Factor          = Σ(re_Item, Π(Σ(re_Quantifier, Reduce("ς", 2)), ε()));
    static final PATTERN re_Term            = Σ(nPush(), ARBNO(Σ(re_Factor, nInc())), Reduce("Σ"), nPop());
    static final PATTERN re_Expression      = Σ(nPush(), re_Term, nInc(), ARBNO(Σ(σ("|"), re_Term, nInc())), Reduce("Π"), nPop());
    static final PATTERN re_RegEx           = Σ(POS(0), re_Expression, Pop(t -> _tree = t), RPOS(0));
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData("")
        @InlineData("A")
        @InlineData("AA")
        @InlineData("AAA")
        @InlineData("A*")
        @InlineData("A+")
        @InlineData("A?")
        @InlineData("A|B")
        @InlineData("A|BC")
        @InlineData("AB|C")
        @InlineData("(A|)")
        @InlineData("(A|B)*")
        @InlineData("(A|B)+")
        @InlineData("(A|B)?")
        @InlineData("(A|B)C")
        @InlineData("(A|)*")
        @InlineData("A|(BC)")
        @InlineData("(AB|CD)")
        @InlineData("(AB*|CD*)")
        @InlineData("((AB)*|(CD)*)")
        @InlineData("(A|(BC))")
        @InlineData("((AB)|C)")
        @InlineData("(Ab|(CD))")
        @InlineData("A(A|B)*B")
        public void re_parses(String rex) { AssertMatch(rex, re_RegEx); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void re_tree_is_list() {
        _tree = null;
        FULLMATCH("A|B", re_RegEx);
        Assert.NotNull(_tree);
        Assert.True(_tree.size() >= 1);
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData("(")
        @InlineData(")")
        @InlineData("*")
        @InlineData("+")
        public void re_no_parse(String bad) { AssertNoMatch(bad, re_RegEx); }
}
