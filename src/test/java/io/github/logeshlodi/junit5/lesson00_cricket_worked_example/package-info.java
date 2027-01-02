/**
 * The worked example for beginners: a one-day match between Chennai Chargers and Mumbai Mavericks,
 * tested with JUnit step by step.
 *
 * <p>Read it with {@code docs/learning/worked-example-cricket.md}. The classes under test are plain
 * Java: {@link StrikeRate}, {@link Overs}, {@link NetRunRate} and {@link Innings}. The tests use one
 * JUnit idea from each stage of the learning order: {@code @Test} and assertions, {@code assertThrows},
 * {@code assertAll}, {@code @Tag}, {@code @ParameterizedTest} with a CSV file and a text block,
 * {@code @Nested} groups per innings, and a {@code @TestFactory} for ball-by-ball tests. The teams
 * and players are made up.
 *
 * <p>Run all of it: {@code ./mvnw test -Dgroups=cricket}.
 */
package io.github.logeshlodi.junit5.lesson00_cricket_worked_example;
