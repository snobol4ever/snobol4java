// TestBase.java — shared constants and assertion helpers
package SNOBOL4.Tests;
import static SNOBOL4.S4.*;
public abstract class TestBase {
    protected static final String DIGITS = "0123456789";
    protected static final String UCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    protected static final String LCASE = "abcdefghijklmnopqrstuvwxyz";
    protected static final String ALPHA = UCASE + LCASE;
    protected static final String ALNUM = ALPHA + DIGITS;
    protected static void AssertMatch  (String subject, PATTERN p) { Assert.NotNull(FULLMATCH(subject, p)); }
    protected static void AssertNoMatch(String subject, PATTERN p) { Assert.Null(FULLMATCH(subject, p)); }
    protected static void AssertFound  (String subject, PATTERN p) { Assert.NotNull(SEARCH(subject, p)); }
    protected static void AssertNotFound(String subject, PATTERN p) { Assert.Null(SEARCH(subject, p)); }
}
