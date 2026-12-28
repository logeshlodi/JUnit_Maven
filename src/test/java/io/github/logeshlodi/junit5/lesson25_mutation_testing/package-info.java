/**
 * Topic 25, mutation testing: do the tests notice a bug? The tool PIT makes small changes in the code
 * ("mutants"), such as {@code >=} into {@code >}, and runs the tests again. A test that fails has
 * "killed" the mutant, which is good. A mutant that survives is a bug nobody would notice.
 * {@code WeakDeliveryFeeTest} and {@code StrongDeliveryFeeTest} both run every line of
 * {@code DeliveryFee}, so their coverage is the same. PIT shows the difference:
 * see {@code docs/mutation-testing.md}.
 */
package io.github.logeshlodi.junit5.lesson25_mutation_testing;
