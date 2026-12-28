package io.github.logeshlodi.junit5.lesson20_parameterized_classes;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.AfterParameterizedClassInvocation;
import org.junit.jupiter.params.BeforeParameterizedClassInvocation;
import org.junit.jupiter.params.Parameter;
import org.junit.jupiter.params.ParameterizedClass;
import org.junit.jupiter.params.converter.ConvertWith;
import org.junit.jupiter.params.provider.CsvSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The second way to take class arguments: {@code @Parameter} fields, with a custom converter on one of them.
 * {@code @BeforeParameterizedClassInvocation} runs once before each set of arguments, which suits
 * expensive setup that depends on the arguments (a test account per role, a connection per region).
 */
@ParameterizedClass(name = "{0} is {1} minor units")
@CsvSource({
        "'12.50 INR', 1250",
        "'0.99 USD', 99",
        "'1000 EUR', 100000"
})
class MoneyFieldInjectionTest {

    private static final Logger LOG = LoggerFactory.getLogger(MoneyFieldInjectionTest.class);

    @Parameter(0)
    @ConvertWith(MoneyConverter.class)
    Money money;

    @Parameter(1)
    long expectedMinorUnits;

    @BeforeParameterizedClassInvocation
    static void before(Money money) {
        // Lifecycle methods get the arguments by index, already converted: the field's type decides.
        LOG.info("Starting the checks for {}", money);
    }

    @AfterParameterizedClassInvocation
    static void after(Money money) {
        LOG.info("Finished the checks for {}", money);
    }

    @Test
    void convertsTheTextToMoney() {
        assertThat(money.currency()).hasSize(3).isUpperCase();
    }

    @Test
    void givesTheAmountInMinorUnits() {
        // Every currency here has two decimals. Real code reads the exponent per currency (JPY has none).
        assertThat(money.minorUnits()).isEqualTo(expectedMinorUnits);
    }
}
