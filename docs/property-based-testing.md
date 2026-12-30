# Property-based testing with jqwik

**What:** Topic 28 states rules that must hold for every input, such as "instalments always add up
to the total", and lets [jqwik](https://jqwik.net/) generate hundreds of inputs to try to break
them. When a property fails, jqwik **shrinks** the input to the smallest example that still fails
and prints the seed, so the failure can be replayed.

**Why:** Example-based tests check the cases you thought of. Bugs live in the cases you did not:
a remainder of 1 paisa, an amount with three decimals, a debit that arrives first. Property-based
tests are cheap insurance for code with arithmetic, parsing, encoding or state, which is most
payments code. They do not replace examples; they sit next to them (`@Example` in the same class).

**How it works:**

1. jqwik is a second JUnit Platform engine. Surefire runs it next to Jupiter, so `mvn verify` runs both.
2. `@Property` marks a test; each `@ForAll` parameter is generated. Constraint annotations
   (`@IntRange`, `@LongRange`, `@StringLength`, `@NumericChars`, `@Size`) shape the values.
3. `@Provide` methods build custom generators (`Arbitrary`), for example "a valid 16-digit PAN"
   from "15 random digits" plus the computed check digit.
4. `Assume.that(...)` discards inputs a property does not apply to. `Statistics.collect` shows how
   often each kind of input was generated, so you know the interesting cases were tried.
5. On failure jqwik reports the original and the shrunk sample and a `seed`; put
   `@Property(seed = "...")` on the test to replay it exactly.

| Property in `PaymentPropertiesTest` | Rule |
| --- | --- |
| `checkDigitMakesTheNumberValid` | any 15 digits plus `CardNumbers.checkDigit` passes Luhn |
| `singleDigitErrorsAreDetected` | Luhn catches every single-digit typo |
| `adjacentSwapsAreDetectedExceptZeroNine` | Luhn catches neighbour swaps, except `09`/`90` (a known blind spot, found as a property) |
| `instalmentsAddUp` | parts sum to the total, and differ by at most one minor unit |
| `formatThenParseRoundTrips` | minor units to text and back, for exponents 0 (JPY), 2 (INR) and 3 (KWD) |
| `ledgerNeverGoesNegative` | any sequence of credits and debits keeps the balance at or above zero |

## Run it

```bash
./mvnw test -Dtest='io.github.logeshlodi.junit5.lesson28_property_based.**'
```

No Docker or browser needed. Try it: in `Instalments.split`, give the remainder to the last part
only (`i == parts - 1 ? remainder : 0`). `instalmentsAddUp` still sums correctly but fails the
"differ by at most one" rule, and jqwik shrinks it to something like `total=2, parts=3`.

## Common properties to look for

- **Round trip:** decode(encode(x)) == x. Serialisers, ISO 8583 packers, CSV writers, formatters.
- **Invariant:** something always holds. Balance >= 0, sum is preserved, list stays sorted.
- **Oracle:** compare with a simpler or older implementation (a new fee engine against the old one).
- **Idempotence:** applying twice equals applying once (dedupe, normalise, `PUT`).
- **Metamorphic:** a known change to the input gives a known change to the output (double the amount,
  the fee doubles up to the cap).

## Interview questions

**Beginner**
- *What is a property-based test?* A test of a rule over many generated inputs instead of a few
  hand-picked ones. (`PaymentPropertiesTest`)
- *What is shrinking?* After a failure the tool simplifies the input step by step and reports the
  smallest one that still fails, which is usually the bug in plain sight.
- *Does it replace example tests?* No. Keep examples for known cases and documentation (`@Example`),
  add properties for rules.
- *How do you run jqwik with JUnit 5 or 6?* Add `net.jqwik:jqwik`; it is its own Platform engine, so
  Surefire runs it with no extra setup.

**Intermediate**
- *How do you find properties?* Round trips, invariants, oracles, idempotence and metamorphic
  relations (see the list above).
- *How do you generate valid domain data?* Combine arbitraries: `strings().numeric().ofLength(15)`
  then `map` to append the check digit (`validPans`). Prefer building valid data over filtering
  random data, which wastes tries.
- *How do you reproduce a failure?* Use the seed jqwik prints (`@Property(seed = "...")`). By default
  jqwik also stores the failing sample and tries it first on the next run (`afterFailure`).
- *How many tries?* Default 1000. Lower it for slow properties in the main build, run more nightly.

**Advanced**
- *Where does property-based testing pay off most in payments?* Money arithmetic (splits, fees,
  rounding, currency exponents), message codecs (ISO 8583, ISO 20022), reconciliation (totals match
  whatever the order), state machines (card lifecycle, refunds never exceed captures).
- *Stateful testing?* Generate sequences of actions and check invariants after each one
  (`ledgerNeverGoesNegative` is a small version); jqwik has `ActionChain` for larger models.
- *How do you know the generator covers the edge cases?* `Statistics.collect` and
  `@StatisticsReport`, plus jqwik's edge cases (0, 1, min, max) that it tries first by default.
- *Property-based vs fuzzing?* Same idea; fuzzers (Jazzer for Java) are coverage-guided and aim at
  crashes and security bugs, property tests check functional rules with structured inputs.
- *Mutation testing and properties?* PIT (topic 25) measures whether tests notice changes; properties
  often kill mutants that example tests miss, because they check many values.

**Common mistakes:** properties that restate the implementation; filtering (`Assume`) away most
inputs; huge unbounded generators that make tests slow; ignoring the shrunk sample and the seed;
using `double` for money in generators.

### Official documentation

- [jqwik user guide](https://jqwik.net/docs/current/user-guide.html)
- [JUnit Platform: test engines](https://docs.junit.org/current/user-guide/#test-engines)
