package JUnit_Maven;

import org.junit.jupiter.api.*;

public class LoginTests {

    @BeforeAll
    static void beforeAll() {
        System.out.println("DB connection created");
    }

    @BeforeEach
    void beforeEach() {
        System.out.println("Opening browser");
    }

    @Test
    void validLoginTest() {
        System.out.println("Executing valid login test");
    }

    @Test
    void invalidLoginTest() {
        System.out.println("Executing invalid login test");
    }

    @AfterEach
    void afterEach() {
        System.out.println("Closing browser");
    }

    @AfterAll
    static void afterAll() {
        System.out.println("DB connection closed");
    }
}
