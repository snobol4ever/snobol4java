// Tests_TreeBank.java — Penn treebank bracketing parsed into nested lists
package SNOBOL4.Tests;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static SNOBOL4.S4.*;
public class Tests_TreeBank extends TestBase {
    static String _tag = "", _wrd = "";
    static List<Object> bank = new ArrayList<>();
    static final Map<String, Integer> tags = new HashMap<>();
    static final Deque<List<Object>> stack = new ArrayDeque<>();
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static void init_list()         { bank = new ArrayList<>(); tags.clear(); stack.clear(); }
    static void push_list(String v) { tags.put(v, tags.getOrDefault(v, 0) + 1); stack.push(new ArrayList<>(List.of(v))); }
    static void push_item(String v) { stack.peek().add(v); }
    static void pop_list()          { var x = stack.pop(); stack.peek().add(x); }
    static void pop_final()         { bank = stack.pop(); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN tb_Delim           = SPAN(" \n");
    static final PATTERN tb_Word            = Σ(NOTANY("( )\n"), BREAK("( )\n"));
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN tb_Group           = Σ( σ("(")
                                               , tb_Word.Δ(v -> _tag = v), λ(() -> push_list(_tag))
                                               , ARBNO( Σ( tb_Delim
                                                         , FENCE( Π( ζ(() -> Tests_TreeBank.tb_Group)
                                                                   , Σ(tb_Word.Δ(v -> _wrd = v), λ(() -> push_item(_wrd)))
                                                                   )
                                                                )
                                                         )
                                                      )
                                               , λ(Tests_TreeBank::pop_list)
                                               , σ(")")
                                               );
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN tb_TreeBank        = Σ( POS(0)
                                               , λ(Tests_TreeBank::init_list)
                                               , λ(() -> push_list("BANK"))
                                               , ARBNO( Σ( λ(() -> push_list("ROOT"))
                                                         , ARBNO(Σ(ζ(() -> tb_Group), FENCE()))
                                                         , tb_Delim
                                                         , FENCE()
                                                         , λ(Tests_TreeBank::pop_list)
                                                         )
                                                      )
                                               , λ(Tests_TreeBank::pop_final)
                                               , RPOS(0)
                                               );
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final String src                 = read("VBGinTASA.dat");
    static final boolean balanceOk          = FULLMATCH(src, Σ(POS(0), BAL(), RPOS(0))) != null;
    static final boolean parseSucceeded     = FULLMATCH(src, tb_TreeBank) != null;
    static String read(String f) { try { return Files.readString(Path.of(f)); } catch (Exception e) { throw new RuntimeException(e); } }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @SuppressWarnings("unchecked")
    static boolean HasTag(List<Object> node, String tag) {
        if (node.size() >= 1 && node.get(0) instanceof String t && t.equals(tag)) return true;
        for (var child : node) if (child instanceof List<?> c && HasTag((List<Object>) c, tag)) return true;
        return false;
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @SuppressWarnings("unchecked")
    static int CountRootsWithTag(String tag) { int count = 0; for (int i = 1; i < bank.size(); i++) if (bank.get(i) instanceof List<?> root && HasTag((List<Object>) root, tag)) count++; return count; }
    @Fact public void treebank_file_is_balanced() { Assert.True(balanceOk); }
    @Fact public void treebank_parse_succeeds() { Assert.True(parseSucceeded); }
    @Fact public void treebank_bank_tag_is_BANK() { Assert.Equal("BANK", bank.get(0)); }
    @Fact public void treebank_contains_multiple_roots() { Assert.True(bank.size() > 2); }
    @SuppressWarnings("unchecked")
    @Fact public void treebank_first_root_tagged_ROOT() { Assert.Equal("ROOT", ((List<Object>) bank.get(1)).get(0)); }
    @Fact public void treebank_ROOT_count_matches_roots() { Assert.Equal(bank.size() - 1, (int) tags.get("ROOT")); }
    @Fact public void treebank_VBG_nodes_present() { Assert.True(CountRootsWithTag("VBG") > 0); }
    @SuppressWarnings("unchecked")
    @Fact public void treebank_first_sentence_contains_VBG() { Assert.True(HasTag((List<Object>) bank.get(1), "VBG")); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void treebank_most_roots_contain_VBG() {
        int rootCount = bank.size() - 1;
        int vbgRoots = CountRootsWithTag("VBG");
        Assert.True(vbgRoots > rootCount / 2, "only " + vbgRoots + " of " + rootCount + " roots contain VBG");
    }
}
