package io.github.logeshlodi.junit5.lesson21_custom_conditions_templates;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;

import io.github.logeshlodi.junit5.lesson21_custom_conditions_templates.CardNetworkContexts.CardNetwork;

/** One {@code @TestTemplate}, four runs: one per card network from {@link CardNetworkContexts}. */
@ExtendWith(CardNetworkContexts.class)
class CardNetworkTemplateTest {

    @TestTemplate
    void sampleNumberHasTheNetworkShape(CardNetwork network) {
        String number = network.sampleNumber();

        assertThat(number).startsWith(network.prefix()).hasSize(network.length());
    }

    @TestTemplate
    void sampleNumberPassesTheLuhnCheck(CardNetwork network) {
        assertThat(Luhn.isValid(network.sampleNumber())).isTrue();
    }

    @Test
    void luhnCatchesOneWrongDigit() {
        assertThat(Luhn.isValid("4111111111111111")).isTrue();
        assertThat(Luhn.isValid("4111111111111112")).isFalse();
        assertThat(Luhn.isValid("41x1")).isFalse();
    }
}
