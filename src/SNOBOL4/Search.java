// Search.java — SEARCH, MATCH, FULLMATCH
//
// Python's GLOBALS(globals()) has no Java counterpart: captures are lambdas, not names.
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
package SNOBOL4;
import SNOBOL4.Trace.logger;
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
public class Search extends Trace {
    Search() { }
    public static Slice SEARCH(String S, PATTERN P) { return SEARCH(S, P, false); }
    public static Slice SEARCH(String S, PATTERN P, boolean exc) {
        Slice slyce = null;
        Ϣ().add(null);
        for (int cursor = 0; cursor <= S.length(); cursor++) {
            try {
                Ϣ().set(Ϣ().size() - 1, new SNOBOL(cursor, S));
                var γ = P.γ();
                if (!γ.MoveNext()) continue; // StopIteration
                slyce = γ.Current;
                logger.info("SEARCH(): \"%s\" ? \"%s\"", S, slyce);
                for (var command : Ϣ(-1).cstack)
                    logger.debug("SEARCH(): %r", command);
                for (var command : Ϣ(-1).cstack)
                    command.run();
                break;
            } catch (F e) { // ABORT, or backtracking into FENCE(): the entire match fails
                logger.info("SEARCH(): ABORT: %r", e.getMessage());
                Ϣ().remove(Ϣ().size() - 1);
                if (exc) throw e;
                return null;
            } catch (RuntimeException e) {
                logger.critical("SEARCH(): Exception: %r", e.getMessage());
                Ϣ().remove(Ϣ().size() - 1);
                throw e;
            }
        }
        Ϣ().remove(Ϣ().size() - 1);
        if (exc && slyce == null) throw new F("FAIL");
        return slyce;
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    public static Slice MATCH    (String S, PATTERN P) { return SEARCH(S, Σ(POS(0), P), false); }
    public static Slice MATCH    (String S, PATTERN P, boolean exc) { return SEARCH(S, Σ(POS(0), P), exc); }
    public static Slice FULLMATCH(String S, PATTERN P) { return SEARCH(S, Σ(POS(0), P, RPOS(0)), false); }
    public static Slice FULLMATCH(String S, PATTERN P, boolean exc) { return SEARCH(S, Σ(POS(0), P, RPOS(0)), exc); }
}
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
