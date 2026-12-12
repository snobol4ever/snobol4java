// Tests_CLAWS.java — CLAWS5 tagged corpus parsed into sentence → word → tag counts
package SNOBOL4.Tests;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import static SNOBOL4.S4.*;
public class Tests_CLAWS extends TestBase {
    static String _num = "", _wrd = "", _tag = "";
    static final Map<Integer, Map<String, Map<String, Integer>>> mem = new HashMap<>();
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static void token() {
        int num = Integer.parseInt(_num);
        if (!mem.containsKey(num)) mem.put(num, new HashMap<>());
        if (!mem.get(num).containsKey(_wrd)) mem.get(num).put(_wrd, new HashMap<>());
        if (!mem.get(num).get(_wrd).containsKey(_tag)) mem.get(num).get(_wrd).put(_tag, 0);
        mem.get(num).get(_wrd).merge(_tag, 1, Integer::sum);
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN cl_Claws           = Σ( POS(0)
                                               , ARBNO( Σ( FENCE( Π( Σ(SPAN(DIGITS).Δ(v -> _num = v), σ("_CRD"), SPAN(" \n"), σ(":_PUN"))
                                                                   , Σ( Σ(NOTANY("_"), BREAK("_")).Δ(v -> _wrd = v)
                                                                      , σ("_")
                                                                      , Σ(ANY(UCASE), SPAN(DIGITS + UCASE)).Δ(v -> _tag = v), λ(Tests_CLAWS::token)
                                                                      )
                                                                   )
                                                              )
                                                         , SPAN(" \n")
                                                         )
                                                      )
                                               , RPOS(0)
                                               );
    static final boolean parseSucceeded     = FULLMATCH(read("CLAWS5inTASA.dat"), cl_Claws) != null;
    static String read(String f) { try { return Files.readString(Path.of(f)); } catch (Exception e) { throw new RuntimeException(e); } }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void claws_parse_succeeds() { Assert.True(parseSucceeded); }
    @Fact public void claws_produces_244_sentences() { Assert.Equal(244, mem.size()); }
    @Fact public void claws_sentence_1_contains_taxing() { Assert.True(mem.get(1).containsKey("taxing")); }
    @Fact public void claws_taxing_tagged_VVG() { Assert.True(mem.get(1).get("taxing").containsKey("VVG")); }
    @Fact public void claws_taxing_VVG_count_is_1() { Assert.Equal(1, (int) mem.get(1).get("taxing").get("VVG")); }
    @Fact public void claws_sentence_1_contains_power() { Assert.True(mem.get(1).containsKey("power")); }
    @Fact public void claws_power_tagged_NN1() { Assert.True(mem.get(1).get("power").containsKey("NN1")); }
    @Fact public void claws_sentence_1_that_tagged_CJT() { Assert.True(mem.get(1).containsKey("That") && mem.get(1).get("That").containsKey("CJT")); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void claws_VVG_tags_appear_across_corpus() {
        int count = 0;
        for (var sent : mem.values()) for (var wordTags : sent.values()) if (wordTags.containsKey("VVG")) count++;
        Assert.True(count > 0);
    }
}
