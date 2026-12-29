# Mutation testing: test your tests

Coverage tells you which lines the tests **ran**. It does not tell you whether the tests would **notice a bug**.
Mutation testing does. The tool [PIT](https://pitest.org/) makes one small change in your code, runs the tests, and
repeats that for many changes.

| Word | Meaning |
| --- | --- |
| mutant | your code with one small change, for example `>=` became `>` |
| killed | a test failed because of the change. Good: the tests would find this bug |
| survived | all tests still pass. Nobody would notice this bug |
| mutation score | the percentage of mutants that were killed |

## See it yourself

`DeliveryFee` has two test classes in `lesson25_mutation_testing`. Both pass.

```bash
./mvnw test-compile org.pitest:pitest-maven:mutationCoverage -Pmutation                                        # strong tests
./mvnw test-compile org.pitest:pitest-maven:mutationCoverage -Pmutation -DtargetTests='*WeakDeliveryFeeTest'   # weak tests
```

| Tests | Lines covered | Mutants killed | Build |
| --- | --- | --- | --- |
| `StrongDeliveryFeeTest` | 7 of 7 | 7 of 7 (100%) | passes |
| `WeakDeliveryFeeTest` | 7 of 7 | 4 of 7 (57%) | **fails**: the profile asks for 100% |

The second command is meant to fail. Open `target/pit-reports/index.html` to see each mutant next to its line.

## What survived, and the test that kills it

| Mutant that survived the weak tests | Why | The value that kills it |
| --- | --- | --- |
| `orderValue < 0` became `<= 0` | nobody tried 0 | an order of 0 is allowed |
| `orderValue >= 50` became `> 50` | nobody tried 50 | an order of exactly 50 is free |
| `if (express)` turned around | the test only asks for "0 or more" | express at 50 costs exactly 3 |

So: check the exact answer, and test **on** each limit and right beside it.

## Good to know

- **Not every mistake becomes a mutant.** With the weak tests you could change the fee from 5 to 6 and stay green, but
  PIT's default changes do not include that one. A score of 100% is a good sign, not a proof.
- **Start small.** Every mutant runs the tests again. Point PIT at important code (prices, rules, permissions), not at
  the whole project, and never at browser tests.
- **Do not chase 100% everywhere.** Some mutants change nothing you can see ("equivalent mutants"). Pick a sensible
  limit for `mutationThreshold`; 100 only suits a class as small as this one.
- **PIT needs green tests first.** It stops when a test fails without any mutant.

## Exercise

Point PIT at `PasswordPolicy` with the tests you find in lesson 7, look at a mutant that survived, and write the test
that kills it:

```bash
./mvnw test-compile org.pitest:pitest-maven:mutationCoverage -Pmutation -DtargetClasses='*PasswordPolicy' -DtargetTests='*ParameterizedExamplesTest' -DmutationThreshold=0
```
