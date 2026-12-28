package io.github.logeshlodi.junit5.lesson21_custom_conditions_templates;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.extension.Extension;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.junit.jupiter.api.extension.TestTemplateInvocationContext;
import org.junit.jupiter.api.extension.TestTemplateInvocationContextProvider;

/**
 * Gives a {@code @TestTemplate} one invocation per card network. Each invocation has its own display
 * name and its own extensions; here a {@link ParameterResolver} that hands the test its {@link CardNetwork}.
 *
 * <p>{@code @ParameterizedTest} and {@code @RepeatedTest} are built on this same extension point.
 * Write your own when each run needs more than arguments: a different browser, a different user,
 * or a different server started for it.
 */
public class CardNetworkContexts implements TestTemplateInvocationContextProvider {

    /** Fictional test numbers in the shape of each network: prefix and length only. */
    static final List<CardNetwork> NETWORKS = List.of(
            new CardNetwork("Visa", "4", 16),
            new CardNetwork("Mastercard", "5", 16),
            new CardNetwork("American Express", "37", 15),
            new CardNetwork("RuPay", "60", 16));

    @Override
    public boolean supportsTestTemplate(ExtensionContext context) {
        return context.getTestMethod()
                .map(method -> method.getParameterCount() == 1 && method.getParameterTypes()[0] == CardNetwork.class)
                .orElse(false);
    }

    @Override
    public Stream<TestTemplateInvocationContext> provideTestTemplateInvocationContexts(ExtensionContext context) {
        return NETWORKS.stream().map(CardNetworkContexts::contextFor);
    }

    private static TestTemplateInvocationContext contextFor(CardNetwork network) {
        return new TestTemplateInvocationContext() {
            @Override
            public String getDisplayName(int invocationIndex) {
                return "[" + invocationIndex + "] " + network.name();
            }

            @Override
            public List<Extension> getAdditionalExtensions() {
                return List.of(new ParameterResolver() {
                    @Override
                    public boolean supportsParameter(ParameterContext parameter, ExtensionContext extension) {
                        return parameter.getParameter().getType() == CardNetwork.class;
                    }

                    @Override
                    public Object resolveParameter(ParameterContext parameter, ExtensionContext extension) {
                        return network;
                    }
                });
            }
        };
    }

    /** A card network and the shape of its card numbers. */
    public record CardNetwork(String name, String prefix, int length) {

        /** A fictional number of the right shape: the prefix, then zeros, then a Luhn check digit. */
        public String sampleNumber() {
            String body = prefix + "0".repeat(length - prefix.length() - 1);
            return body + Luhn.checkDigit(body);
        }
    }
}
