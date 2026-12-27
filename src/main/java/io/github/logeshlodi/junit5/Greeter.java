package io.github.logeshlodi.junit5;

/**
 * The small class under test for the first examples.
 *
 * <p>It started as the Maven quickstart "Hello World!". It now has one method with real
 * behaviour, so the first tests check something instead of {@code assertTrue(true)}.
 */
public final class Greeter {

    private Greeter() {
        // Utility class: only static methods.
    }

    /**
     * Builds a greeting.
     *
     * @param name who to greet; blank or {@code null} greets the world
     * @return for example {@code "Hello, Logesh!"}
     */
    public static String greet(String name) {
        String who = (name == null || name.isBlank()) ? "World" : name.strip();
        return "Hello, " + who + "!";
    }

    /**
     * Prints a greeting. Run it from the IDE ("Run As &gt; Java Application" in Eclipse, the green
     * arrow in IntelliJ).
     *
     * @param args optional name to greet
     */
    public static void main(String[] args) {
        System.out.println(greet(args.length > 0 ? args[0] : null));
    }
}
