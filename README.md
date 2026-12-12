# SNOBOL4java

A Java port of the SNOBOL4 pattern-matching engine, ported from
[SNOBOL4csharp](https://github.com/LCherryholmes/SNOBOL4csharp) and
[SNOBOL4python](https://github.com/LCherryholmes/SNOBOL4python).
Part of the SNOBOL4 language-family project alongside
**SNOBOL4python**, **SNOBOL4csharp** and **SNOBOL4clojure**.

Patterns are first-class objects. Matching is lazy and backtracking.
Captures use plain Java lambdas.

```java
import static SNOBOL4.S4.*;

static String word = "", rest = "";

var ident = Σ(POS(0), ANY(ALPHA), NSPAN(ALNUM), RPOS(0));
var csv   = Σ(BREAK(",").Δ(v -> word = v), σ(","), REM().Δ(v -> rest = v));

FULLMATCH("Hello123", ident);          // → [0:8]
SEARCH("apple,42", csv);               // word="apple"  rest="42"
```

---

## Generators without `yield`

Each pattern's `γ()` is a generator in Python (`yield`) and C# (`yield return`). It
yields one match after another, and backtracking resumes it. The Clojure port
builds the same thing from `lazy-seq` continuations.

Java has no generator statement. Its `yield` keyword only returns a value from a
`switch` expression. So each `γ()` here returns a `Generator`: a hand-written
version of the state machine the C# compiler builds from a `yield return` method.

```java
@Override public Generator γ() { return new Generator() {
    int pos0;                                         // locals that live across a yield are fields
    @Override protected boolean advance() { switch (state) {
        case 0:                                       // first MoveNext(): run to the first yield
            pos0 = Ϣ(-1).pos;
            Ϣ(-1).pos = Ϣ(-1).subject.length();
            return yield_return(1, new Slice(pos0, Ϣ(-1).pos));   // yield return …; resume at case 1
        case 1:                                       // backtracking: the code after the yield
            Ϣ(-1).pos = pos0;
            return yield_break();                     // yield break
    } return yield_break(); }
}; }
```

`Generator` has C#'s `MoveNext()` / `Current`. It is also a Java `Iterator<Slice>`
and `Iterable<Slice>`, so `for (var sl : P.γ())` works.
Java does not allow a `case` label inside a loop. So a generator that yields
from inside a loop (ARB, BAL, BREAKX, Σ, Π, ρ, ARBNO) first switches on `state`
to the resume point, then runs the loop body.

## Mapping from C#

| C#                              | Java                                      |
|---------------------------------|-------------------------------------------|
| `using static SNOBOL4.S4;`      | `import static SNOBOL4.S4.*;`             |
| `IEnumerable<Slice> γ()` + `yield return` | `Generator γ()` + `yield_return(state, slice)` |
| `Ϣ[^1]` (Python `Ϣ[-1]`)        | `Ϣ(-1)`; the stack itself is `Ϣ()`        |
| `P + Q`, `P \| Q`, `P & Q`      | `Σ(P, Q, …)` or `P.Σ(Q)`; `Π(P, Q, …)` or `P.Π(Q)`; `ρ(P, Q)` or `P.ρ(Q)` |
| `~P`                            | `π(P)` or `P.π()`                         |
| `P * (v => x = v)` (Python `@`) | `δ(P, v -> x = v)` or `P.δ(v -> x = v)`   |
| `P % (v => x = v)`              | `Δ(P, v -> x = v)` or `P.Δ(v -> x = v)`   |
| a `string` as a pattern         | a `String` anywhere `Σ Π ρ π ARBNO FENCE δ Δ` take an `Object` |
| `Slice?` (null = no match)      | `Slice` (null = no match)                 |
| `Func<string>`, `Func<int>`     | `Supplier<String>`, `IntSupplier`         |
| `Action<string>`, `Action<int>`, `Func<bool>`, `Action` | `Consumer<String>`, `IntConsumer`, `BooleanSupplier`, `Runnable` |

Java has no partial classes. The nine source files are nine classes in an
inheritance chain, `Core ← Primitives ← Composition ← Assignment ← ShiftReduce ←
Regex ← Trace ← Search ← Functions ← S4`. Static methods and nested classes are
inherited, so `S4` exposes them all under one name, as C#'s `static partial class S4` does.

## Layout

```
SNOBOL4java/
  src/SNOBOL4/
    Core.java          F  Γ  Generator  PATTERN  Slice  NULL  SNOBOL (match frame)  Ϣ
    Primitives.java    σ ANY NOTANY SPAN NSPAN BREAK BREAKX POS RPOS LEN TAB RTAB REM
                       ARB MARB BAL ε FAIL ABORT SUCCEED α ω FENCE
    Composition.java   Σ Π ρ π ARBNO MARBNO ζ
    Assignment.java    δ Δ Θ θ Λ λ
    ShiftReduce.java   nPush nInc nPop Shift Reduce Pop
    Regex.java         Φ φ
    Trace.java         logging logger TRACE
    Search.java        SEARCH MATCH FULLMATCH
    Functions.java     UCASE LCASE DIGITS ALPHABET GT LT EQ … REPLACE DUPL …
    S4.java            the end of the chain: import static SNOBOL4.S4.*
  tests/SNOBOL4/Tests/
    Fact Theory InlineData Assert TestRunner   a small xUnit-style harness (no dependencies)
    TestBase.java      shared constants and assertion helpers
    Tests_*.java       one file per Tests_*.cs of SNOBOL4csharp, case for case
  Makefile
```

## Build and test

Requires JDK 21 or newer. There are no other dependencies.

```bash
make build                 # build/classes and build/SNOBOL4.jar
make test                  # every Tests_* class
make test T=Tests_FENCE_P  # one class
```
