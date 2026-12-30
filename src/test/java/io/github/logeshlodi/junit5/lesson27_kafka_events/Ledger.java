package io.github.logeshlodi.junit5.lesson27_kafka_events;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What the consumer keeps: the captured balance per payment and the order events arrived in.
 *
 * <p>It is idempotent: Kafka delivers at least once, so the same event can arrive twice (after a
 * consumer restart or a producer retry). The event id is remembered and a repeat is ignored.
 */
final class Ledger {

    private final Map<String, Long> captured = new LinkedHashMap<>();
    private final Map<String, List<PaymentEvent.Type>> history = new LinkedHashMap<>();
    private final Set<String> seenEventIds = new HashSet<>();
    private int duplicates;

    synchronized boolean apply(PaymentEvent event) {
        if (!seenEventIds.add(event.eventId())) {
            duplicates++;
            return false;
        }
        history.computeIfAbsent(event.paymentId(), id -> new ArrayList<>()).add(event.type());
        long delta = switch (event.type()) {
            case AUTHORISED -> 0;
            case CAPTURED -> event.amountMinor();
            case REFUNDED -> -event.amountMinor();
        };
        captured.merge(event.paymentId(), delta, Long::sum);
        return true;
    }

    synchronized long captured(String paymentId) {
        return captured.getOrDefault(paymentId, 0L);
    }

    synchronized List<PaymentEvent.Type> history(String paymentId) {
        return List.copyOf(history.getOrDefault(paymentId, List.of()));
    }

    synchronized int applied() {
        return seenEventIds.size();
    }

    synchronized int duplicates() {
        return duplicates;
    }
}
