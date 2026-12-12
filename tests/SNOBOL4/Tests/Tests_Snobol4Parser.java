// Tests_Snobol4Parser.java — a SNOBOL4 parser written as one pattern, run over roman.inc
package SNOBOL4.Tests;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static SNOBOL4.S4.*;
public class Tests_Snobol4Parser extends TestBase {
    final PrintStream _out; // xUnit's ITestOutputHelper: shown only when a test fails
    public Tests_Snobol4Parser() { _out = new PrintStream(new ByteArrayOutputStream()); }
    static final String nl = "\n", tab = "\t";
    static String _tx = "", _thx = "", _sf = "", _brackets = "";
    static List<Object> _tree = null;
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static String upr(String s) { return s.toUpperCase(java.util.Locale.ROOT); }
    static PATTERN match(String subject, PATTERN pattern) { return Λ(() -> SEARCH(subject, pattern) != null); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static PATTERN icase(String str) {
        PATTERN p = ε();
        for (char ch : str.toCharArray()) p = p.Σ(Character.isLetter(ch) ? σ(upr(String.valueOf(ch))).Π(σ(String.valueOf(ch).toLowerCase(java.util.Locale.ROOT))) : σ(String.valueOf(ch)));
        return p;
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN sno_TxInList   = Σ(POS(0).Π(σ(" ")), σ(() -> upr(_tx)), σ(" ").Π(RPOS(0)));
    static final String sno_SpecialNms  = "ABORT CONTINUE END FRETURN NRETURN RETURN SCONTINUE START";
    static final String sno_BuiltinVars = "ABORT ARB BAL FAIL FENCE INPUT OUTPUT REM TERMINAL";
    static final String sno_ProtKwds    = "ABORT ALPHABET ARB BAL FAIL FENCE FILE FNCLEVEL "
                                        + "LASTFILE LASTLINE LASTNO LCASE LINE REM RTNTYPE "
                                        + "STCOUNT STNO SUCCEED UCASE";
    static final String sno_UnprotKwds  = "ABEND ANCHOR CASE CODE COMPARE DUMP ERRLIMIT "
                                        + "ERRTEXT ERRTYPE FTRACE INPUT MAXLNGTH OUTPUT "
                                        + "PROFILE STLIMIT TRACE TRIM FULLSCAN";
    static final String sno_Functions   = "ANY APPLY ARBNO ARG ARRAY ATAN BACKSPACE BREAK BREAKX "
                                        + "CHAR CHOP CLEAR CODE COLLECT CONVERT COPY COS DATA "
                                        + "DATATYPE DATE DEFINE DETACH DIFFER DUMP DUPL EJECT "
                                        + "ENDFILE EQ EVAL EXIT EXP FENCE FIELD GE GT HOST "
                                        + "IDENT INPUT INTEGER ITEM LE LEN LEQ LGE LGT LLE "
                                        + "LLT LN LNE LOAD LOCAL LPAD LT NE NOTANY OPSYN OUTPUT "
                                        + "POS PROTOTYPE REMDR REPLACE REVERSE REWIND RPAD RPOS "
                                        + "RSORT RTAB SET SETEXIT SIN SIZE SORT SPAN SQRT STOPTR "
                                        + "SUBSTR TAB TABLE TAN TIME TRACE TRIM UNLOAD";
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN sno_Integer    = SPAN(DIGITS);
    static final PATTERN sno_DQ         = Σ(σ("\""), BREAK("\"" + nl), σ("\""));
    static final PATTERN sno_SQ         = Σ(σ("'"), BREAK("'" + nl), σ("'"));
    static final PATTERN sno_String     = Π(ζ(() -> Tests_Snobol4Parser.sno_SQ), ζ(() -> Tests_Snobol4Parser.sno_DQ));
    static final PATTERN sno_Real       = Π( Σ( SPAN(DIGITS)
                                              , Π(Σ(σ("."), FENCE(SPAN(DIGITS).Π(ε()))), ε())
                                              , Π(σ("E"), σ("e"))
                                              , Π(σ("+"), σ("-"), ε())
                                              , SPAN(DIGITS)
                                              )
                                           , Σ(SPAN(DIGITS), σ("."), FENCE(SPAN(DIGITS).Π(ε())))
                                           );
    static final PATTERN sno_Id         = Σ(ANY(UCASE + LCASE), FENCE(SPAN("." + DIGITS + UCASE + "_" + LCASE).Π(ε())));
    static final PATTERN sno_Function   = Σ(SPAN("." + DIGITS + UCASE + "_" + LCASE).δ(v -> _tx = v), match(sno_Functions, ζ(() -> Tests_Snobol4Parser.sno_TxInList)));
    static final PATTERN sno_BuiltinVar = Σ(SPAN("." + DIGITS + UCASE + "_" + LCASE).δ(v -> _tx = v), match(sno_BuiltinVars, ζ(() -> Tests_Snobol4Parser.sno_TxInList)));
    static final PATTERN sno_SpecialNm  = Σ(SPAN("." + DIGITS + UCASE + "_" + LCASE).δ(v -> _tx = v), match(sno_SpecialNms, ζ(() -> Tests_Snobol4Parser.sno_TxInList)));
    static final PATTERN sno_ProtKwd    = Σ(σ("&"), SPAN(UCASE + LCASE).δ(v -> _tx = v), match(sno_ProtKwds, ζ(() -> Tests_Snobol4Parser.sno_TxInList)));
    static final PATTERN sno_UnprotKwd  = Σ(σ("&"), SPAN(UCASE + LCASE).δ(v -> _tx = v), match(sno_UnprotKwds, ζ(() -> Tests_Snobol4Parser.sno_TxInList)));
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN sno_Gray       = Π(ζ(() -> Tests_Snobol4Parser.sno_White), ε());
    static final PATTERN sno_White      = Π( Σ( SPAN(" " + tab)
                                              , FENCE(Π(Σ(σ(nl), Π(σ("+"), σ(".")), FENCE(SPAN(" " + tab).Π(ε()))), ε()))
                                              )
                                           , Σ(σ(nl), Π(σ("+"), σ(".")), FENCE(SPAN(" " + tab).Π(ε())))
                                           );
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final Map<String, PATTERN> sno_Op = new HashMap<>();
    static {
        sno_Op.put("=",  Σ(ζ(() -> Tests_Snobol4Parser.sno_White), σ("="), ζ(() -> Tests_Snobol4Parser.sno_White)));
        sno_Op.put("?",  Σ(ζ(() -> Tests_Snobol4Parser.sno_White), σ("?"), ζ(() -> Tests_Snobol4Parser.sno_White)));
        sno_Op.put("|",  Σ(ζ(() -> Tests_Snobol4Parser.sno_White), σ("|"), ζ(() -> Tests_Snobol4Parser.sno_White)));
        sno_Op.put("+",  Σ(ζ(() -> Tests_Snobol4Parser.sno_White), σ("+"), ζ(() -> Tests_Snobol4Parser.sno_White)));
        sno_Op.put("-",  Σ(ζ(() -> Tests_Snobol4Parser.sno_White), σ("-"), ζ(() -> Tests_Snobol4Parser.sno_White)));
        sno_Op.put("/",  Σ(ζ(() -> Tests_Snobol4Parser.sno_White), σ("/"), ζ(() -> Tests_Snobol4Parser.sno_White)));
        sno_Op.put("*",  Σ(ζ(() -> Tests_Snobol4Parser.sno_White), σ("*"), ζ(() -> Tests_Snobol4Parser.sno_White)));
        sno_Op.put("^",  Σ(ζ(() -> Tests_Snobol4Parser.sno_White), σ("^"), ζ(() -> Tests_Snobol4Parser.sno_White)));
        sno_Op.put("!",  Σ(ζ(() -> Tests_Snobol4Parser.sno_White), σ("!"), ζ(() -> Tests_Snobol4Parser.sno_White)));
        sno_Op.put("**", Σ(ζ(() -> Tests_Snobol4Parser.sno_White), σ("**"), ζ(() -> Tests_Snobol4Parser.sno_White)));
        sno_Op.put("$",  Σ(ζ(() -> Tests_Snobol4Parser.sno_White), σ("$"), ζ(() -> Tests_Snobol4Parser.sno_White)));
        sno_Op.put(".",  Σ(ζ(() -> Tests_Snobol4Parser.sno_White), σ("."), ζ(() -> Tests_Snobol4Parser.sno_White)));
        sno_Op.put("&",  Σ(ζ(() -> Tests_Snobol4Parser.sno_White), σ("&"), ζ(() -> Tests_Snobol4Parser.sno_White)));
        sno_Op.put("@",  Σ(ζ(() -> Tests_Snobol4Parser.sno_White), σ("@"), ζ(() -> Tests_Snobol4Parser.sno_White)));
        sno_Op.put("#",  Σ(ζ(() -> Tests_Snobol4Parser.sno_White), σ("#"), ζ(() -> Tests_Snobol4Parser.sno_White)));
        sno_Op.put("%",  Σ(ζ(() -> Tests_Snobol4Parser.sno_White), σ("%"), ζ(() -> Tests_Snobol4Parser.sno_White)));
        sno_Op.put("~",  Σ(ζ(() -> Tests_Snobol4Parser.sno_White), σ("~"), ζ(() -> Tests_Snobol4Parser.sno_White)));
        sno_Op.put(",",  Σ(ζ(() -> Tests_Snobol4Parser.sno_Gray), σ(","), ζ(() -> Tests_Snobol4Parser.sno_Gray)));
        sno_Op.put("(",  Σ(σ("("), ζ(() -> Tests_Snobol4Parser.sno_Gray)));
        sno_Op.put("[",  Σ(σ("["), ζ(() -> Tests_Snobol4Parser.sno_Gray)));
        sno_Op.put("<",  Σ(σ("<"), ζ(() -> Tests_Snobol4Parser.sno_Gray)));
        sno_Op.put(")",  Σ(ζ(() -> Tests_Snobol4Parser.sno_Gray), σ(")")));
        sno_Op.put("]",  Σ(ζ(() -> Tests_Snobol4Parser.sno_Gray), σ("]")));
        sno_Op.put(">",  Σ(ζ(() -> Tests_Snobol4Parser.sno_Gray), σ(">")));
    }
    static PATTERN τ(String op) { return sno_Op.get(op); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN sno_ExprList   = Σ( nPush()
                                           , ζ(() -> Tests_Snobol4Parser.sno_XList)
                                           , Reduce("ExprList", n -> n > 1 ? n : null)
                                           , nPop()
                                           );
    static final PATTERN sno_XList      = Σ( nInc()
                                           , Π(ζ(() -> Tests_Snobol4Parser.sno_Expr), Shift())
                                           , FENCE(Π(Σ(τ(","), ζ(() -> Tests_Snobol4Parser.sno_XList)), ε()))
                                           );
    static final PATTERN sno_Expr       = ζ(() -> Tests_Snobol4Parser.sno_Expr0);
    static final PATTERN sno_Expr0      = Σ(ζ(() -> Tests_Snobol4Parser.sno_Expr1), FENCE(Π(Σ(τ("="), ζ(() -> Tests_Snobol4Parser.sno_Expr0), Reduce("=", 2)), ε())));
    static final PATTERN sno_Expr1      = Σ(ζ(() -> Tests_Snobol4Parser.sno_Expr2), FENCE(Π(Σ(τ("?"), ζ(() -> Tests_Snobol4Parser.sno_Expr1), Reduce("?", 2)), ε())));
    static final PATTERN sno_Expr2      = Σ(ζ(() -> Tests_Snobol4Parser.sno_Expr3), FENCE(Π(Σ(τ("&"), ζ(() -> Tests_Snobol4Parser.sno_Expr2), Reduce("&", 2)), ε())));
    static final PATTERN sno_Expr3      = Σ(nPush(), ζ(() -> Tests_Snobol4Parser.sno_X3), Reduce("|", n -> n > 1 ? n : null), nPop());
    static final PATTERN sno_X3         = Σ(nInc(), ζ(() -> Tests_Snobol4Parser.sno_Expr4), FENCE(Π(Σ(τ("|"), ζ(() -> Tests_Snobol4Parser.sno_X3)), ε())));
    static final PATTERN sno_Expr4      = Σ(nPush(), ζ(() -> Tests_Snobol4Parser.sno_X4), Reduce("..", n -> n > 1 ? n : null), nPop());
    static final PATTERN sno_X4         = Σ(nInc(), ζ(() -> Tests_Snobol4Parser.sno_Expr5), FENCE(Π(Σ(ζ(() -> Tests_Snobol4Parser.sno_White), ζ(() -> Tests_Snobol4Parser.sno_X4)), ε())));
    static final PATTERN sno_Expr5      = Σ(ζ(() -> Tests_Snobol4Parser.sno_Expr6), FENCE(Π(Σ(τ("@"), ζ(() -> Tests_Snobol4Parser.sno_Expr5), Reduce("@", 2)), ε())));
    static final PATTERN sno_Expr6      = Σ( ζ(() -> Tests_Snobol4Parser.sno_Expr7)
                                           , FENCE(Π( Σ(τ("+"), ζ(() -> Tests_Snobol4Parser.sno_Expr6), Reduce("+", 2))
                                                    , Σ(τ("-"), ζ(() -> Tests_Snobol4Parser.sno_Expr6), Reduce("-", 2))
                                                    , ε()
                                                    ))
                                           );
    static final PATTERN sno_Expr7      = Σ(ζ(() -> Tests_Snobol4Parser.sno_Expr8), FENCE(Π(Σ(τ("#"), ζ(() -> Tests_Snobol4Parser.sno_Expr7), Reduce("#", 2)), ε())));
    static final PATTERN sno_Expr8      = Σ(ζ(() -> Tests_Snobol4Parser.sno_Expr9), FENCE(Π(Σ(τ("/"), ζ(() -> Tests_Snobol4Parser.sno_Expr8), Reduce("/", 2)), ε())));
    static final PATTERN sno_Expr9      = Σ(ζ(() -> Tests_Snobol4Parser.sno_Expr10), FENCE(Π(Σ(τ("*"), ζ(() -> Tests_Snobol4Parser.sno_Expr9), Reduce("*", 2)), ε())));
    static final PATTERN sno_Expr10     = Σ(ζ(() -> Tests_Snobol4Parser.sno_Expr11), FENCE(Π(Σ(τ("%"), ζ(() -> Tests_Snobol4Parser.sno_Expr10), Reduce("%", 2)), ε())));
    static final PATTERN sno_Expr11     = Σ( ζ(() -> Tests_Snobol4Parser.sno_Expr12)
                                           , FENCE(Π( Σ(Π(τ("^"), τ("!"), τ("**")), ζ(() -> Tests_Snobol4Parser.sno_Expr11), Reduce("^", 2))
                                                    , ε()
                                                    ))
                                           );
    static final PATTERN sno_Expr12     = Σ( ζ(() -> Tests_Snobol4Parser.sno_Expr13)
                                           , FENCE(Π( Σ(τ("$"), ζ(() -> Tests_Snobol4Parser.sno_Expr12), Reduce("$", 2))
                                                    , Σ(τ("."), ζ(() -> Tests_Snobol4Parser.sno_Expr12), Reduce(".", 2))
                                                    , ε()
                                                    ))
                                           );
    static final PATTERN sno_Expr13     = Σ(ζ(() -> Tests_Snobol4Parser.sno_Expr14), FENCE(Π(Σ(τ("~"), ζ(() -> Tests_Snobol4Parser.sno_Expr13), Reduce("~", 2)), ε())));
    static final PATTERN sno_Expr14     = Π( Σ(σ("@"), ζ(() -> Tests_Snobol4Parser.sno_Expr14), Reduce("@", 1))
                                           , Σ(σ("~"), ζ(() -> Tests_Snobol4Parser.sno_Expr14), Reduce("~", 1))
                                           , Σ(σ("?"), ζ(() -> Tests_Snobol4Parser.sno_Expr14), Reduce("?", 1))
                                           , Σ(ζ(() -> Tests_Snobol4Parser.sno_ProtKwd).Δ(v -> _thx = v), Shift("ProtKwd", () -> _thx))
                                           , Σ(ζ(() -> Tests_Snobol4Parser.sno_UnprotKwd).Δ(v -> _thx = v), Shift("UnprotKwd", () -> _thx))
                                           , Σ(σ("&"), ζ(() -> Tests_Snobol4Parser.sno_Expr14), Reduce("&", 1))
                                           , Σ(σ("+"), ζ(() -> Tests_Snobol4Parser.sno_Expr14), Reduce("+", 1))
                                           , Σ(σ("-"), ζ(() -> Tests_Snobol4Parser.sno_Expr14), Reduce("-", 1))
                                           , Σ(σ("*"), ζ(() -> Tests_Snobol4Parser.sno_Expr14), Reduce("*", 1))
                                           , Σ(σ("$"), ζ(() -> Tests_Snobol4Parser.sno_Expr14), Reduce("$", 1))
                                           , Σ(σ("."), ζ(() -> Tests_Snobol4Parser.sno_Expr14), Reduce(".", 1))
                                           , Σ(σ("!"), ζ(() -> Tests_Snobol4Parser.sno_Expr14), Reduce("!", 1))
                                           , Σ(σ("%"), ζ(() -> Tests_Snobol4Parser.sno_Expr14), Reduce("%", 1))
                                           , Σ(σ("/"), ζ(() -> Tests_Snobol4Parser.sno_Expr14), Reduce("/", 1))
                                           , Σ(σ("#"), ζ(() -> Tests_Snobol4Parser.sno_Expr14), Reduce("#", 1))
                                           , Σ(σ("="), ζ(() -> Tests_Snobol4Parser.sno_Expr14), Reduce("=", 1))
                                           , Σ(σ("|"), ζ(() -> Tests_Snobol4Parser.sno_Expr14), Reduce("|", 1))
                                           , ζ(() -> Tests_Snobol4Parser.sno_Expr15)
                                           );
    static final PATTERN sno_Expr15     = Σ( ζ(() -> Tests_Snobol4Parser.sno_Expr17)
                                           , FENCE(Π( Σ(nPush(), ζ(() -> Tests_Snobol4Parser.sno_Expr16), Reduce("[]", n -> n + 1), nPop())
                                                    , ε()
                                                    ))
                                           );
    static final PATTERN sno_Expr16     = Σ( nInc()
                                           , Π( Σ(τ("["), ζ(() -> Tests_Snobol4Parser.sno_ExprList), τ("]"))
                                              , Σ(τ("<"), ζ(() -> Tests_Snobol4Parser.sno_ExprList), τ(">"))
                                              )
                                           , FENCE(Π(ζ(() -> Tests_Snobol4Parser.sno_Expr16), ε()))
                                           );
    static final PATTERN sno_Expr17     = FENCE(Π( Σ( nPush()
                                                      , τ("(")
                                                      , ζ(() -> Tests_Snobol4Parser.sno_Expr)
                                                      , Π( Σ(τ(","), ζ(() -> Tests_Snobol4Parser.sno_XList), Reduce(",", n -> n + 1))
                                                         , Σ(ε(), Reduce("()", 1))
                                                         )
                                                      , τ(")")
                                                      , nPop()
                                                      )
                                                 , Σ( ζ(() -> Tests_Snobol4Parser.sno_Function).Δ(v -> _thx = v), Shift("Function", () -> _thx)
                                                    , τ("(")
                                                    , ζ(() -> Tests_Snobol4Parser.sno_ExprList)
                                                    , τ(")")
                                                    , Reduce("Call", 2)
                                                    )
                                                 , Σ( ζ(() -> Tests_Snobol4Parser.sno_Id).Δ(v -> _thx = v), Shift("Id", () -> _thx)
                                                    , τ("(")
                                                    , ζ(() -> Tests_Snobol4Parser.sno_ExprList)
                                                    , τ(")")
                                                    , Reduce("Call", 2)
                                                    )
                                                 , Σ(ζ(() -> Tests_Snobol4Parser.sno_BuiltinVar).Δ(v -> _thx = v), Shift("BuiltinVar", () -> _thx))
                                                 , Σ(ζ(() -> Tests_Snobol4Parser.sno_SpecialNm).Δ(v -> _thx = v), Shift("SpecialNm", () -> _thx))
                                                 , Σ(ζ(() -> Tests_Snobol4Parser.sno_Id).Δ(v -> _thx = v), Shift("Id", () -> _thx))
                                                 , Σ(ζ(() -> Tests_Snobol4Parser.sno_String).Δ(v -> _thx = v), Shift("String", () -> _thx))
                                                 , Σ(ζ(() -> Tests_Snobol4Parser.sno_Real).Δ(v -> _thx = v), Shift("Real", () -> _thx))
                                                 , Σ(ζ(() -> Tests_Snobol4Parser.sno_Integer).Δ(v -> _thx = v), Shift("Integer", () -> _thx))
                                                 ));
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN sno_SGoto      = Π(σ("S"), σ("s")).Δ(v -> _sf = "S");
    static final PATTERN sno_FGoto      = Π(σ("F"), σ("f")).Δ(v -> _sf = "F");
    static final PATTERN sno_SorF       = Π(ζ(() -> Tests_Snobol4Parser.sno_SGoto), ζ(() -> Tests_Snobol4Parser.sno_FGoto));
    static final PATTERN sno_Target     = Π( Σ(τ("(").Δ(v -> _brackets = "()"), ζ(() -> Tests_Snobol4Parser.sno_Expr), τ(")"))
                                           , Σ(τ("<").Δ(v -> _brackets = "<>"), ζ(() -> Tests_Snobol4Parser.sno_Expr), τ(">"))
                                           );
    static final PATTERN sno_Goto       = Σ( ζ(() -> Tests_Snobol4Parser.sno_Gray)
                                           , σ(":")
                                           , ζ(() -> Tests_Snobol4Parser.sno_Gray)
                                           , FENCE(Π( Σ( ζ(() -> Tests_Snobol4Parser.sno_Target)
                                                       , Reduce(() -> ":" + _brackets, 1)
                                                       , Shift()
                                                       )
                                                    , Σ( ζ(() -> Tests_Snobol4Parser.sno_SorF)
                                                       , ζ(() -> Tests_Snobol4Parser.sno_Target)
                                                       , Reduce(() -> ":" + _sf + _brackets, 1)
                                                       , FENCE(Π( Σ(ζ(() -> Tests_Snobol4Parser.sno_Gray), ζ(() -> Tests_Snobol4Parser.sno_SorF), ζ(() -> Tests_Snobol4Parser.sno_Target), Reduce(() -> ":" + _sf + _brackets, 1))
                                                                , Shift()
                                                                ))
                                                       )
                                                    ))
                                           );
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN sno_Control    = Σ(σ("-"), BREAK(nl + ";"));
    static final PATTERN sno_Comment    = Σ(σ("*"), BREAK(nl));
    static final PATTERN sno_Label      = Σ(BREAK(" " + tab + nl + ";").Δ(v -> _thx = v), Shift("Label", () -> _thx));
    static final PATTERN sno_Stmt       = Σ( ζ(() -> Tests_Snobol4Parser.sno_Label)
                                           , Π( Σ( ζ(() -> Tests_Snobol4Parser.sno_White)
                                                 , ζ(() -> Tests_Snobol4Parser.sno_Expr14)
                                                 , FENCE(Π( Σ( Shift()
                                                             , ζ(() -> Tests_Snobol4Parser.sno_White)
                                                             , Π( Σ(σ("=").Δ(v -> _thx = v), Shift("=", () -> _thx), ζ(() -> Tests_Snobol4Parser.sno_White), ζ(() -> Tests_Snobol4Parser.sno_Expr))
                                                                , Σ(σ("=").Δ(v -> _thx = v), Shift("=", () -> _thx), Shift())
                                                                )
                                                             )
                                                          , Σ( Π(τ("?"), ζ(() -> Tests_Snobol4Parser.sno_White))
                                                             , ζ(() -> Tests_Snobol4Parser.sno_Expr1)
                                                             , FENCE(Π( Σ( ζ(() -> Tests_Snobol4Parser.sno_White)
                                                                         , Π( Σ(σ("=").Δ(v -> _thx = v), Shift("=", () -> _thx), ζ(() -> Tests_Snobol4Parser.sno_White), ζ(() -> Tests_Snobol4Parser.sno_Expr))
                                                                            , Σ(σ("=").Δ(v -> _thx = v), Shift("=", () -> _thx), Shift())
                                                                            )
                                                                         )
                                                                      , Σ(Shift(), Shift())
                                                                      ))
                                                             )
                                                          , Σ( Shift()
                                                             , Shift()
                                                             , Shift()
                                                             )
                                                          ))
                                                 )
                                              , Σ( Shift()
                                                 , Shift()
                                                 , Shift()
                                                 , Shift()
                                                 )
                                              )
                                           , FENCE(Π( ζ(() -> Tests_Snobol4Parser.sno_Goto)
                                                    , Σ(Shift(), Shift())
                                                    ))
                                           , ζ(() -> Tests_Snobol4Parser.sno_Gray)
                                           );
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN sno_Commands   = Σ(ζ(() -> Tests_Snobol4Parser.sno_Command), FENCE(Π(ζ(() -> Tests_Snobol4Parser.sno_Commands), ε())));
    static final PATTERN sno_Command    = Σ( nInc()
                                           , FENCE(Π( Σ( ζ(() -> Tests_Snobol4Parser.sno_Comment).Δ(v -> _thx = v), Shift("comment", () -> _thx)
                                                       , Reduce("Comment", 1)
                                                       , σ(nl)
                                                       )
                                                    , Σ( ζ(() -> Tests_Snobol4Parser.sno_Control).Δ(v -> _thx = v), Shift("control", () -> _thx)
                                                       , Reduce("Control", 1)
                                                       , Π(σ(nl), σ(";"))
                                                       )
                                                    , Σ(ζ(() -> Tests_Snobol4Parser.sno_Stmt), Reduce("Stmt", 7), Π(σ(nl), σ(";")))
                                                    ))
                                           );
    static final PATTERN sno_Parse      = Σ(nPush(), ARBNO(ζ(() -> Tests_Snobol4Parser.sno_Command)), Reduce("Parse", n -> n), nPop());
    static final PATTERN sno_Compiland  = Σ( nPush()
                                           , ARBNO(ζ(() -> Tests_Snobol4Parser.sno_Command))
                                           , Reduce("Parse", n -> n)
                                           , Π( Σ(icase("END"), Π(Σ(σ(" "), BREAK(nl), σ(nl)), σ(nl)), ARBNO(Σ(BREAK(nl), σ(nl))))
                                              , ε()
                                              )
                                           , nPop()
                                           );
    static final PATTERN sno_Program    = Σ(POS(0), ζ(() -> Tests_Snobol4Parser.sno_Compiland), Pop(t -> _tree = t), RPOS(0));
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final String src             = ReadAllText("roman.inc");
    static final boolean parseSucceeded = FULLMATCH(src, sno_Program) != null;
    static String ReadAllText(String path) { try { return Files.readString(Path.of(path)); } catch (IOException e) { throw new UncheckedIOException(e); } }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @SuppressWarnings("unchecked")
    static List<List<Object>> Commands() { var cmds = new ArrayList<List<Object>>(); if (_tree != null) for (int i = 1; i < _tree.size(); i++) if (_tree.get(i) instanceof List<?> cmd) cmds.add((List<Object>) cmd); return cmds; }
    static boolean HasCommand(String tag) { for (var cmd : Commands()) if (cmd.size() > 0 && cmd.get(0) instanceof String t && t.equals(tag)) return true; return false; }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static String PrettyPrint(Object node) { return PrettyPrint(node, 0); }
    static String PrettyPrint(Object node, int indent) {
        var sb = new StringBuilder();
        var pad = " ".repeat(indent * 2);
        if (node instanceof List<?> list) {
            if (list.size() == 0) { sb.append(pad + "[]"); return sb.toString(); }
            var tag = list.get(0) != null ? list.get(0).toString() : "?";
            if (list.size() == 1) {
                sb.append(pad + "[" + tag + "]");
            } else if (list.size() == 2 && list.get(1) instanceof String) {
                sb.append(pad + "[" + tag + ", \"" + list.get(1) + "\"]");
            } else {
                sb.append(pad + "[" + tag).append('\n');
                for (int i = 1; i < list.size(); i++) sb.append(PrettyPrint(list.get(i), indent + 1)).append('\n');
                sb.append(pad + "]");
            }
        } else {
            sb.append(pad + node);
        }
        return sb.toString();
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void parse_roman_inc_succeeds() { Assert.True(parseSucceeded, "Compiland pattern did not match roman.inc"); }
    @Fact public void parse_tree_root_is_Parse() { Assert.Equal("Parse", _tree.get(0)); }
    @Fact public void parse_tree_has_commands() { Assert.True(_tree.size() > 1, "Parse tree has no commands"); }
    @Fact public void parse_tree_has_Comment() { Assert.True(HasCommand("Comment"), "Expected at least one Comment node"); }
    @Fact public void parse_tree_has_Stmt() { Assert.True(HasCommand("Stmt"), "Expected at least one Stmt node"); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void parse_every_Stmt_has_7_children() {
        for (var cmd : Commands()) if (cmd.get(0) instanceof String t && t.equals("Stmt")) Assert.Equal(8, cmd.size());
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void parse_tree_prints() {
        _out.println("=== SNOBOL4 Parse Tree for roman.inc ===");
        _out.println(PrettyPrint(_tree));
        Assert.NotNull(_tree);
    }
}
