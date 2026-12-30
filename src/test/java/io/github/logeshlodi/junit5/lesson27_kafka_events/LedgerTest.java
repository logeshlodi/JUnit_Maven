package io.github.logeshlodi.junit5.lesson27_kafka_events;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import io.github.logeshlodi.junit5.lesson27_kafka_events.PaymentEvent.Type;

/**
 * The consumer's rules without a broker: most checks of an event handler belong here, fast and on
 * every machine. The Kafka test then proves the wiring (keys, offsets, dead letters) once.
 */
@DisplayName("Topic 27: ledger and event parsing (no Docker)")
class LedgerTest {

    @Test
    void captureAndRefundChangeTheBalance() {
        Ledger ledger = new Ledger();

        ledger.apply(new PaymentEvent("p1", "e1", Type.AUTHORISED, 1000));
        ledger.apply(new PaymentEvent("p1", "e2", Type.CAPTURED, 1000));
        ledger.apply(new PaymentEvent("p1", "e3", Type.REFUNDED, 250));

        assertThat(ledger.captured("p1")).isEqualTo(750);
        assertThat(ledger.history("p1")).containsExactly(Type.AUTHORISED, Type.CAPTURED, Type.REFUNDED);
    }

    @Test
    void theSameEventIdIsAppliedOnce() {
        Ledger ledger = new Ledger();
        PaymentEvent capture = new PaymentEvent("p1", "e1", Type.CAPTURED, 500);

        assertThat(ledger.apply(capture)).isTrue();
        assertThat(ledger.apply(capture)).isFalse();

        assertThat(ledger.captured("p1")).isEqualTo(500);
        assertThat(ledger.duplicates()).isEqualTo(1);
    }

    @Test
    void valueRoundTrips() {
        PaymentEvent event = new PaymentEvent("p1", "e1", Type.CAPTURED, 2599);

        assertThat(PaymentEvent.parse("p1", event.value())).isEqualTo(event);
    }

    @ParameterizedTest(name = "poison message: \"{0}\"")
    @ValueSource(strings = {"", "e1,CAPTURED", ",CAPTURED,10", "e1,CAPTURED,ten", "e1,CAPTURED,0", "e1,UNKNOWN,10"})
    void brokenValuesAreRejected(String value) {
        assertThatThrownBy(() -> PaymentEvent.parse("p1", value)).isInstanceOf(IllegalArgumentException.class);
    }
}
