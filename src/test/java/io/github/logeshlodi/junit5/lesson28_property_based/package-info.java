/**
 * Topic 28, property-based testing with jqwik: instead of a handful of examples, state a rule that
 * must hold for every input (a property), let the engine generate hundreds of inputs, and when one
 * fails, let it shrink the input to the smallest failing example. The code under test is payments
 * arithmetic: Luhn check digits, splitting an amount into instalments, minor-unit formatting and a
 * ledger that must never go negative. Learning note and interview questions:
 * {@code docs/property-based-testing.md}.
 */
package io.github.logeshlodi.junit5.lesson28_property_based;
