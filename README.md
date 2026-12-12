# SNOBOL4java
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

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
yields one match after another, and backtracking resumes it. Java has no generator
statement: its `yield` keyword only returns a value from a `switch` expression.
So `Core.Generator` builds one from continuations, as SNOBOL4clojure does with
`lazy-seq`. A `γ` reads in order: the code before the yield, then the yield, then
the code that runs on backtracking.

```java
@Override public Generator γ() { return new Generator() { @Override protected Step body() {
    int pos0 = Ϣ(-1).pos;
    Ϣ(-1).pos = Ϣ(-1).subject.length();
    return yield_return(new Slice(pos0, Ϣ(-1).pos), () -> {    // yield return …;
        Ϣ(-1).pos = pos0;                                       // the code after the yield, run on backtracking
        return yield_break();
    });
} }; }
```

| C#                                          | Java                                                   |
|---------------------------------------------|--------------------------------------------------------|
| `yield return x;` then the rest             | `return yield_return(x, () -> { the rest });`          |
| `yield return x;` at the end                | `return yield_return(x);`                              |
| `yield break;`, or falling off the end      | `return yield_break();`                                |
| `foreach (var _1 in P.γ()) yield return _1;` then the rest | `return yield_from(P.γ(), () -> the rest);` |
| `foreach (var _1 in P.γ()) { …; yield return _1; … }` | `return for_each(P.γ(), (_1, next) -> { …; return yield_return(_1, () -> { …; return next.resume(); }); });` |
| a loop with a `yield` inside                | a method `loop()` that the code after its yield calls again |
| a local that lives across a `yield`         | a field of the `Generator`, or an effectively final local the lambda captures |

`body()` runs at the first `MoveNext()`, and each later `MoveNext()` runs one
continuation, so resuming never deepens the Java stack. `Generator` has C#'s
`MoveNext()` / `Current`, and is also a Java `Iterator<Slice>` and `Iterable<Slice>`,
so `for (var sl : P.γ())` works.

**The cost:** each yield allocates its continuation lambda, and the JIT can't inline
through the continuation calls. On grammar-heavy work (the Porter stemmer, the
JSON parsers) this is about 2× slower than writing each generator as a hand-coded
`switch (state)` state machine, as the C# compiler does. It is still about 20×
faster than SNOBOL4clojure.

## Mapping from C#

| C#                              | Java                                      |
|---------------------------------|-------------------------------------------|
| `using static SNOBOL4.S4;`      | `import static SNOBOL4.S4.*;`             |
| `IEnumerable<Slice> γ()` + `yield return` | `Generator γ()` + `yield_return(slice, () -> …)` |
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
    Core.java          F  Γ  Generator  Step  PATTERN  Slice  NULL  SNOBOL (match frame)  Ϣ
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
