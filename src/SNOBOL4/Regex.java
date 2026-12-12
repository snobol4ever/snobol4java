// Regex.java — regular-expression patterns: Φ (immediate assignment), φ (conditional assignment)
//
// Named groups are passed to N(name, value).  Groups that did not participate are skipped.
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
package SNOBOL4;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
public class Regex extends ShiftReduce {
    Regex() { }
    public static PATTERN Φ(String rex, BiConsumer<String, String> N)  { return new _Φ(rex, N); }
    public static PATTERN φ(String rex, BiConsumer<String, String> N)  { return new _φ(rex, N); }
    static final ConcurrentHashMap<String, Pattern> _rexs = new ConcurrentHashMap<>();
    static Pattern re_compile(String rex) { return _rexs.computeIfAbsent(rex, r -> Pattern.compile("\\G(?:" + r + ")", Pattern.MULTILINE)); }
    static Matcher re_match(String rex, String subject, int pos) { // C#'s Regex.Match(subject, pos) anchored by \G at pos
        var matches = re_compile(rex).matcher(subject);
        matches.region(pos, subject.length()).useTransparentBounds(true).useAnchoringBounds(false);
        return matches.lookingAt() ? matches : null;
    }
    static List<Map.Entry<String, Integer>> named_groups(Matcher matches) { // the named groups in group-number order
        var groups = new ArrayList<>(matches.pattern().namedGroups().entrySet());
        groups.sort(Map.Entry.comparingByValue());
        return groups;
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // Regular Expression pattern matching (with immediate assignments)
    public static final class _Φ extends PATTERN {
        final String rex; final BiConsumer<String, String> N;
        public _Φ(String rex, BiConsumer<String, String> N) { this.rex = rex; this.N = N; }
        @Override public String toString() { return "Φ(" + pformat(rex) + ")"; }
        @Override public Generator γ() { return new Generator() {
            int pos0;
            @Override protected boolean advance() { switch (state) {
                case 0:
                    var matches = re_match(rex, Ϣ(-1).subject, Ϣ(-1).pos);
                    if (matches != null) {
                        pos0 = Ϣ(-1).pos;
                        if (pos0 == matches.start()) {
                            Ϣ(-1).pos = matches.end();
                            for (var g : named_groups(matches))
                                if (matches.group(g.getValue()) != null)
                                    N.accept(g.getKey(), matches.group(g.getValue()));
                            return yield_return(1, new Slice(pos0, Ϣ(-1).pos));
                        } else throw new RuntimeException("Yikes! Internal error.");
                    }
                    return yield_break();
                case 1:
                    Ϣ(-1).pos = pos0;
                    return yield_break();
            } return yield_break(); }
        }; }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    // Regular Expression pattern matching (with conditional assignments)
    public static final class _φ extends PATTERN {
        final String rex; final BiConsumer<String, String> N;
        public _φ(String rex, BiConsumer<String, String> N) { this.rex = rex; this.N = N; }
        @Override public String toString() { return "φ(" + pformat(rex) + ")"; }
        @Override public Generator γ() { return new Generator() {
            int pos0, push_count;
            @Override protected boolean advance() { switch (state) {
                case 0:
                    var matches = re_match(rex, Ϣ(-1).subject, Ϣ(-1).pos);
                    if (matches != null) {
                        pos0 = Ϣ(-1).pos;
                        if (pos0 == matches.start()) {
                            Ϣ(-1).pos = matches.end();
                            push_count = 0;
                            for (var g : named_groups(matches)) {
                                if (matches.group(g.getValue()) != null) {
                                    push_count += 1;
                                    var name = g.getKey(); var value = matches.group(g.getValue());
                                    Ϣ(-1).cstack.add(() -> N.accept(name, value));
                                }
                            }
                            return yield_return(1, new Slice(pos0, Ϣ(-1).pos));
                        } else throw new RuntimeException("Yikes! Internal error.");
                    }
                    return yield_break();
                case 1:
                    for (int i = 0; i < push_count; i++)
                        Ϣ(-1).cstack.remove(Ϣ(-1).cstack.size() - 1);
                    Ϣ(-1).pos = pos0;
                    return yield_break();
            } return yield_break(); }
        }; }
    }
}
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
