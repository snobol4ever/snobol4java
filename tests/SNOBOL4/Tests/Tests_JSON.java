// Tests_JSON.java — a JSON recognizer and tree builder as one pattern
package SNOBOL4.Tests;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import static SNOBOL4.S4.*;
public class Tests_JSON extends TestBase {
    static final String bslash = "\\", tabch = "\t", lf = "\n", cr = "\r", dq = "\"", dig = "0123456789", hex = "0123456789abcdefABCDEF";
    static String _jxn = "", _jxk = "", _jxs = "";
    static final List<Object> vs = new ArrayList<>();
    static final List<String> ks = new ArrayList<>();
    static final Deque<int[]> frames = new ArrayDeque<>(); // (vb, kb)
    static int dep, maxdep, nObj, nArr, nStr, nInt, nReal, nBool, nNull;
    static final Map<Character, String> esc = Map.of('"', dq, '\\', bslash, '/', "/", 'b', "\b", 'f', "\f", 'n', lf, 'r', cr, 't', tabch);
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static String jdec(String s) {
        if (s.indexOf('\\') < 0) return s;
        var r = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) != '\\') r.append(s.charAt(i));
            else if (s.charAt(++i) == 'u') { r.append((char) Integer.parseInt(s.substring(i + 1, i + 5), 16)); i += 4; }
            else r.append(esc.get(s.charAt(i)));
        }
        return r.toString();
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static void init() { vs.clear(); ks.clear(); frames.clear(); dep = maxdep = nObj = nArr = nStr = nInt = nReal = nBool = nNull = 0; }
    static void pobj() { dep++; maxdep = Math.max(dep, maxdep); frames.push(new int[] { vs.size(), ks.size() }); }
    static void parr() { pobj(); }
    static void ekey() { ks.add(jdec(_jxk)); }
    static void estr() { nStr++; vs.add(jdec(_jxs)); }
    static void etru() { nBool++; vs.add(true); }
    static void efal() { nBool++; vs.add(false); }
    static void enul() { nNull++; vs.add(null); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static void eobj() {
        var f = frames.pop(); int vb = f[0], kb = f[1];
        var t = new LinkedHashMap<String, Object>();
        for (int i = 0; i < vs.size() - vb; i++) t.put(ks.get(kb + i), vs.get(vb + i));
        vs.subList(vb, vs.size()).clear();
        ks.subList(kb, ks.size()).clear();
        dep--;
        nObj++;
        vs.add(t);
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static void earr() { int vb = frames.pop()[0]; var a = new ArrayList<Object>(vs.subList(vb, vs.size())); vs.subList(vb, vs.size()).clear(); dep--; nArr++; vs.add(a); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static void enum_() {
        if (_jxn.indexOf('.') < 0 && _jxn.indexOf('e') < 0 && _jxn.indexOf('E') < 0) { nInt++; vs.add(Long.parseLong(_jxn)); }
        else { nReal++; vs.add(Double.parseDouble(_jxn)); }
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN js_ws          = FENCE(SPAN(" " + tabch + lf + cr).Π(ε()));
    static final PATTERN js_escape      = Σ( σ(bslash)
                                           , Π( ANY(dq + "/bfnrt" + bslash)
                                              , Σ(σ("u"), ANY(hex), ANY(hex), ANY(hex), ANY(hex))
                                              )
                                           );
    static final PATTERN js_chunk       = BREAK(dq + bslash + lf + cr);
    static final PATTERN js_strbody     = Σ(js_chunk, ARBNO(Σ(js_escape, js_chunk)));
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN js_number      = Σ( FENCE(σ("-").Π(ε()))
                                           , Π(σ("0"), Σ(ANY("123456789"), FENCE(SPAN(dig).Π(ε()))))
                                           , FENCE(Π(Σ(σ("."), SPAN(dig)), ε()))
                                           , FENCE(Π(Σ(ANY("eE"), FENCE(ANY("+-").Π(ε())), SPAN(dig)), ε()))
                                           ).Δ(v -> _jxn = v);
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN js_key         = Σ(σ(dq), js_strbody.Δ(v -> _jxk = v), σ(dq), λ(Tests_JSON::ekey));
    static final PATTERN js_string      = Σ(σ(dq), js_strbody.Δ(v -> _jxs = v), σ(dq), λ(Tests_JSON::estr));
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final PATTERN js_member      = Σ(js_ws, js_key, js_ws, σ(":"), ζ(() -> Tests_JSON.js_element));
    static final PATTERN js_object      = Σ( σ("{"), λ(Tests_JSON::pobj)
                                           , Π(Σ(js_member, ARBNO(Σ(σ(","), js_member))), js_ws)
                                           , σ("}"), λ(Tests_JSON::eobj), FENCE()
                                           );
    static final PATTERN js_array       = Σ( σ("["), λ(Tests_JSON::parr)
                                           , Π(Σ(ζ(() -> Tests_JSON.js_element), ARBNO(Σ(σ(","), ζ(() -> Tests_JSON.js_element)))), js_ws)
                                           , σ("]"), λ(Tests_JSON::earr), FENCE()
                                           );
    static final PATTERN js_value       = Π( js_string
                                           , Σ(js_number, λ(Tests_JSON::enum_))
                                           , js_object
                                           , js_array
                                           , Σ(σ("true"), λ(Tests_JSON::etru))
                                           , Σ(σ("false"), λ(Tests_JSON::efal))
                                           , Σ(σ("null"), λ(Tests_JSON::enul))
                                           );
    static final PATTERN js_element     = Σ(js_ws, ζ(() -> Tests_JSON.js_value), js_ws);
    static final PATTERN js_json        = Σ(POS(0), λ(Tests_JSON::init), js_element, RPOS(0));
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static boolean Parse(String src, Object[] root) { root[0] = null; if (FULLMATCH(src, js_json) == null) return false; root[0] = vs.get(0); return true; } // C#'s out object? root
    static Object Root(String src) { var root = new Object[1]; Assert.True(Parse(src, root), "JSON match failed"); return root[0]; }
    static String DataType(Object v) { return v instanceof Map ? "jobj" : v instanceof List ? "ARRAY" : v instanceof Long ? "INTEGER" : v instanceof Double ? "REAL" : "STRING"; }
    static String ReadAllText(String path) { try { return Files.readString(Path.of(path)); } catch (IOException e) { throw new UncheckedIOException(e); } }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static String Report(String src) {
        var root = new Object[1];
        if (!Parse(src, root)) return "Pattern match failed\n";
        return "input bytes=" + src.getBytes(StandardCharsets.UTF_8).length + "\nroot=" + DataType(root[0]) + "\nobjects=" + nObj + "\narrays=" + nArr + "\nstrings=" + nStr + "\nintegers=" + nInt + "\nreals=" + nReal + "\n"
             + "booleans=" + nBool + "\nnulls=" + nNull + "\nmaxdepth=" + maxdep + "\n";
    }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final String json_in = "{\"name\":\"SNOBOL4\",\"version\":4,\"tags\":[\"string\",\"pattern\"],\"active\":true,\"score\":null}\n";
    static final String json_out = "input bytes=86\nroot=jobj\nobjects=1\narrays=1\nstrings=3\nintegers=1\nreals=0\nbooleans=1\nnulls=1\nmaxdepth=2\n";
    static final String citm_out = "input bytes=1727204\nroot=jobj\nobjects=10937\narrays=10451\nstrings=735\nintegers=14392\nreals=0\nbooleans=0\nnulls=1263\nmaxdepth=8\n";
    static final String twitter_out = "input bytes=631514\nroot=jobj\nobjects=1264\narrays=1050\nstrings=4754\nintegers=2108\nreals=1\nbooleans=2791\nnulls=1946\nmaxdepth=10\n";
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void json_in_matches_oracle() { Assert.Equal(json_out, Report(json_in)); }
    @Fact public void citm_catalog_matches_oracle() { Assert.Equal(citm_out, Report(ReadAllText("citm_catalog.json"))); }
    @Fact public void twitter_matches_oracle() { Assert.Equal(twitter_out, Report(ReadAllText("twitter.json"))); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    static final String JSON_sample =
"""
{  "list":
      [ {
        "id": 1,
        "first_name": "Jeanette",
        "last_name": "Penddreth",
        "email": "jpenddreth0@census.gov",
        "gender": "Female",
        "average": 0.75,
        "single": true,
        "ip_address": "26.58.193.2",
        "start_date": "2025-02-06"
        }
      , {
        "id": 2,
        "first_name": "Giavani",
        "last_name": "Frediani",
        "email": "gfrediani1@senate.gov",
        "gender": "Male",
        "average": -1.25,
        "single": false,
        "ip_address": "229.179.4.212",
        "start_date": "2024-12-31"
        }
      ]
}""";
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @SuppressWarnings("unchecked") static List<Object> JsonList() { return (List<Object>) ((Map<String, Object>) Root(JSON_sample)).get("list"); }
    @SuppressWarnings("unchecked") static Map<String, Object> Rec(int i) { return (Map<String, Object>) JsonList().get(i); }
    @Fact public void json_recognizes() { Assert.True(Parse(JSON_sample, new Object[1])); }
    @Fact public void json_list_length_is_2() { Assert.Equal(2, JsonList().size()); }
    @Fact public void r0_id() { Assert.Equal(1L, Rec(0).get("id")); }
    @Fact public void r0_first_name() { Assert.Equal("Jeanette", Rec(0).get("first_name")); }
    @Fact public void r0_last_name() { Assert.Equal("Penddreth", Rec(0).get("last_name")); }
    @Fact public void r0_email() { Assert.Equal("jpenddreth0@census.gov", Rec(0).get("email")); }
    @Fact public void r0_gender() { Assert.Equal("Female", Rec(0).get("gender")); }
    @Fact public void r0_average() { Assert.Equal(0.75, Rec(0).get("average")); }
    @Fact public void r0_single() { Assert.Equal(true, Rec(0).get("single")); }
    @Fact public void r0_ip_address() { Assert.Equal("26.58.193.2", Rec(0).get("ip_address")); }
    @Fact public void r0_start_date() { Assert.Equal("2025-02-06", Rec(0).get("start_date")); }
    @Fact public void r1_id() { Assert.Equal(2L, Rec(1).get("id")); }
    @Fact public void r1_first_name() { Assert.Equal("Giavani", Rec(1).get("first_name")); }
    @Fact public void r1_last_name() { Assert.Equal("Frediani", Rec(1).get("last_name")); }
    @Fact public void r1_email() { Assert.Equal("gfrediani1@senate.gov", Rec(1).get("email")); }
    @Fact public void r1_gender() { Assert.Equal("Male", Rec(1).get("gender")); }
    @Fact public void r1_average() { Assert.Equal(-1.25, Rec(1).get("average")); }
    @Fact public void r1_single() { Assert.Equal(false, Rec(1).get("single")); }
    @Fact public void r1_ip_address() { Assert.Equal("229.179.4.212", Rec(1).get("ip_address")); }
    @Fact public void r1_start_date() { Assert.Equal("2024-12-31", Rec(1).get("start_date")); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData({"0", "INTEGER"})
        @InlineData({"-0", "INTEGER"})
        @InlineData({"42", "INTEGER"})
        @InlineData({"-3", "INTEGER"})
        @InlineData({"3.14", "REAL"})
        @InlineData({"-1.25", "REAL"})
        @InlineData({"1e10", "REAL"})
        @InlineData({"1E+2", "REAL"})
        @InlineData({"-1.5e-3", "REAL"})
        public void number_parses(String src, String type) { Assert.Equal(type, DataType(Root(src))); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData({"\"hello\"", "hello"})
        @InlineData({"\"\"", ""})
        @InlineData({"\"hello world\"", "hello world"})
        @InlineData({"\"a\\nb\"", "a\nb"})
        @InlineData({"\"\\\"q\\\"\"", "\"q\""})
        @InlineData({"\"a\\/b\\\\c\"", "a/b\\c"})
        @InlineData({"\"caf\\u00e9\"", "café"})
        public void string_decodes(String src, String expected) { Assert.Equal(expected, Root(src)); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData({"true", "true"})
        @InlineData({"false", "false"})
        public void bool_parses(String src, boolean expected) { Assert.Equal(expected, Root(src)); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData({"{}", "jobj", "0"})
        @InlineData({" { } ", "jobj", "0"})
        @InlineData({"[]", "ARRAY", "0"})
        @InlineData({" [ ] ", "ARRAY", "0"})
        @InlineData({"[1, \"two\", 3.0, true, null]", "ARRAY", "5"})
        @InlineData({"{\"a\": [1, {\"b\": null}], \"c\": {}}", "jobj", "2"})
        public void container_parses(String src, String type, int count) {
            var root = Root(src);
            Assert.Equal(type, DataType(root));
            Assert.Equal(count, root instanceof List<?> a ? a.size() : ((Map<?, ?>) root).size());
        }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Fact public void null_parses() { var root = new Object[1]; Assert.True(Parse("null", root)); Assert.Null(root[0]); }
    @Fact public void nested_maxdepth() { Assert.True(Parse("{\"a\": [1, {\"b\": [[]]}]}", new Object[1])); Assert.Equal(5, maxdep); }
/*----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------*/
    @Theory
        @InlineData("")
        @InlineData("+7")
        @InlineData("01")
        @InlineData("1.")
        @InlineData(".5")
        @InlineData("1e")
        @InlineData("-")
        @InlineData("\"abc")
        @InlineData("\"a\\xb\"")
        @InlineData("\"a\nb\"")
        @InlineData("{")
        @InlineData("[1,]")
        @InlineData("[1 2]")
        @InlineData("{,}")
        @InlineData("{\"a\" 1}")
        @InlineData("{a: 1}")
        @InlineData("True")
        public void invalid_json_fails(String src) { Assert.False(Parse(src, new Object[1])); }
}
