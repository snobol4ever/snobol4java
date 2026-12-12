// Functions.java — SNOBOL4 built-in functions (counterpart of SNOBOL4python/SNOBOL4functions.py)
//
// Python signals failure by raising; Java predicates return boolean, so they drop straight into Λ(() -> ...).
// The environment, I/O, DEFINE/DATA and control-flow functions have no Java counterpart.
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
package SNOBOL4;
import java.time.LocalDate;
import java.util.Objects;
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
public class Functions extends Search {
    Functions() { }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // SNOBOL4 standard string constants
    public static final String UCASE    = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    public static final String LCASE    = "abcdefghijklmnopqrstuvwxyz";
    public static final String DIGITS   = "0123456789";
    public static final String ALPHABET = _alphabet();
    static String _alphabet() { var sb = new StringBuilder(); for (int i = 0; i < 256; i++) sb.append((char) i); return sb.toString(); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // Integer comparison functions
    public static boolean GT(long i1, long i2) { return i1 >  i2; }
    public static boolean LT(long i1, long i2) { return i1 <  i2; }
    public static boolean EQ(long i1, long i2) { return i1 == i2; }
    public static boolean GE(long i1, long i2) { return i1 >= i2; }
    public static boolean LE(long i1, long i2) { return i1 <= i2; }
    public static boolean NE(long i1, long i2) { return i1 != i2; }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // String comparison functions
    public static boolean LGT(String s1, String s2) { return s1.compareTo(s2) >  0; }
    public static boolean LLT(String s1, String s2) { return s1.compareTo(s2) <  0; }
    public static boolean LEQ(String s1, String s2) { return s1.compareTo(s2) == 0; }
    public static boolean LGE(String s1, String s2) { return s1.compareTo(s2) >= 0; }
    public static boolean LLE(String s1, String s2) { return s1.compareTo(s2) <= 0; }
    public static boolean LNE(String s1, String s2) { return s1.compareTo(s2) != 0; }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // Identity / difference
    public static boolean IDENT(Object d1, Object d2)  { return Objects.equals(d1, d2); }
    public static boolean DIFFER(Object d1, Object d2) { return !Objects.equals(d1, d2); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // String utilities
    public static String LPAD(String s1, int i)             { return LPAD(s1, i, ' '); }
    public static String LPAD(String s1, int i, char s2)    { return s1.length() >= i ? s1 : String.valueOf(s2).repeat(i - s1.length()) + s1; }
    public static String RPAD(String s1, int i)             { return RPAD(s1, i, ' '); }
    public static String RPAD(String s1, int i, char s2)    { return s1.length() >= i ? s1 : s1 + String.valueOf(s2).repeat(i - s1.length()); }
    public static String DUPL(String s, int i)              { return s.repeat(Math.max(0, i)); }
    public static String REPLACE(String s1, String s2, String s3) {
        var sb = new StringBuilder(s1.length());
        for (char c : s1.toCharArray()) { int k = s2.lastIndexOf(c); sb.append(k >= 0 && k < s3.length() ? s3.charAt(k) : c); }
        return sb.toString();
    }
    public static String REVERSE(String s)                  { return new StringBuilder(s).reverse().toString(); }
    public static int    SIZE(String s)                     { return s.length(); }
    public static String TRIM(String s)                     { return s.strip(); }
    public static String SUBSTITUTE(String subject, Slice slyce, String replacement) { return subject.substring(0, slyce.start) + replacement + subject.substring(slyce.stop); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // Type / conversion functions
    public static int     ASCII(String c)           { return c.charAt(0); }
    public static String  CHAR(int i)               { return String.valueOf((char) i); }
    public static String  DATATYPE(Object d)        { return d.getClass().getSimpleName(); }
    public static String  DATE()                    { return LocalDate.now().toString(); }
    public static long    TIME()                    { return (System.nanoTime() - _started) / 1000; } // microseconds since start
    public static boolean INTEGER(Object d)         { try { Long.parseLong(String.valueOf(d).strip()); return true; } catch (NumberFormatException e) { return false; } }
    public static long    REMDR(long i1, long i2)   { return i1 % i2; }
    static final long _started = System.nanoTime();
}
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
