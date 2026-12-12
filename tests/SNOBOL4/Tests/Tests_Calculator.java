// Tests_Calculator.java — recursive expression grammars, with and without FENCE
package SNOBOL4.Tests;
import java.nio.file.Files;
import java.nio.file.Path;
import static SNOBOL4.S4.*;
public class Tests_Calculator extends TestBase {
    // C# assigns pattern locals that ζ lambdas read later; Java lambdas cannot read a reassigned local, so each is a one-element array.
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static PATTERN calculator_1_match() {
        PATTERN[] I = {null}, V = {null}, A = {null}, F = {null}, T = {null}, X = {null}, C = {null};
        I[0] = SPAN(DIGITS);
        V[0] = ANY(LCASE);
        A[0] = Π(I[0], V[0], Σ(σ("("), ζ(() -> X[0]), σ(")")));
        F[0] = Π(Σ(σ("+"), ζ(() -> F[0])), Σ(σ("-"), ζ(() -> F[0])), A[0]);
        T[0] = Π(Σ(F[0], σ("*"), ζ(() -> T[0])), Σ(F[0], σ("/"), ζ(() -> T[0])), F[0]);
        X[0] = Π(Σ(T[0], σ("+"), ζ(() -> X[0])), Σ(T[0], σ("-"), ζ(() -> X[0])), T[0]);
        C[0] = Σ(POS(0), ARBNO(Σ(X[0], σ("\n"))), RPOS(0));
        return C[0];
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static PATTERN calculator_1_match_fence() {
        PATTERN[] I = {null}, V = {null}, A = {null}, F = {null}, T = {null}, X = {null}, C = {null};
        I[0] = SPAN(DIGITS);
        V[0] = ANY(LCASE);
        A[0] = FENCE(Π(I[0], V[0], Σ(σ("("), ζ(() -> X[0]), σ(")"))));
        F[0] = FENCE(Π(Σ(σ("+"), ζ(() -> F[0])), Σ(σ("-"), ζ(() -> F[0])), A[0]));
        T[0] = FENCE(Π(Σ(F[0], σ("*"), ζ(() -> T[0])), Σ(F[0], σ("/"), ζ(() -> T[0])), F[0]));
        X[0] = FENCE(Π(Σ(T[0], σ("+"), ζ(() -> X[0])), Σ(T[0], σ("-"), ζ(() -> X[0])), T[0]));
        C[0] = Σ(POS(0), ARBNO(Σ(X[0], σ("\n"))), RPOS(0));
        return C[0];
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static PATTERN calculator_2_match() {
        PATTERN[] V = {null}, I = {null}, A = {null}, F = {null}, T = {null}, X = {null}, eol = {null}, C = {null};
        V[0] = ANY("abcdefghijklmnopqrstuvwxyz");
        I[0] = SPAN("0123456789");
        A[0] = Π(V[0], I[0], Σ(σ("("), ζ(() -> X[0]), σ(")")));
        F[0] = Π(A[0], Σ(ANY("+-"), ζ(() -> F[0])));
        T[0] = Σ(F[0], ARBNO(Σ(ANY("*/"), F[0])));
        X[0] = Σ(T[0], ARBNO(Σ(ANY("+-"), T[0])));
        eol[0] = σ("\n");
        C[0] = Σ(POS(0), ARBNO(Σ(X[0], eol[0])), RPOS(0));
        return C[0];
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static PATTERN calculator_2_match_fence() {
        PATTERN[] V = {null}, I = {null}, A = {null}, F = {null}, T = {null}, X = {null}, eol = {null}, C = {null};
        V[0] = ANY("abcdefghijklmnopqrstuvwxyz");
        I[0] = SPAN("0123456789");
        A[0] = FENCE(Π(V[0], I[0], Σ(σ("("), ζ(() -> X[0]), σ(")"))));
        F[0] = FENCE(Π(A[0], Σ(ANY("+-"), ζ(() -> F[0]))));
        T[0] = Σ(F[0], ARBNO(Σ(ANY("*/"), F[0])));
        X[0] = Σ(T[0], ARBNO(Σ(ANY("+-"), T[0])));
        eol[0] = σ("\n");
        C[0] = Σ(POS(0), ARBNO(Σ(X[0], eol[0])), RPOS(0));
        return C[0];
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static void calculator(PATTERN C) throws Exception {
        Assert.NotNull(SEARCH(Files.readString(Path.of("calculator.input")), C));
        Assert.NotNull(SEARCH("1+2*(x-3)\n-y/4\n", C));
        Assert.NotNull(SEARCH("", C));
        Assert.Null(SEARCH("1+\n", C));
        Assert.Null(SEARCH("(1+2\n", C));
        Assert.Null(SEARCH("1+2", C));
        Assert.Null(SEARCH("A\n", C));
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void calculator_1() throws Exception { calculator(calculator_1_match()); }
    @Fact public void calculator_1_fence() throws Exception { calculator(calculator_1_match_fence()); }
    @Fact public void calculator_2() throws Exception { calculator(calculator_2_match()); }
    @Fact public void calculator_2_fence() throws Exception { calculator(calculator_2_match_fence()); }
}
