package io.github.logeshlodi.junit5.lesson27_kafka_events;

/**
 * One event about a payment. On the topic the key is {@code paymentId} and the value is
 * {@code eventId,type,amountMinor}. Real systems use JSON or Avro with a schema registry; a fixed
 * text format keeps this lesson free of extra libraries.
 */
record PaymentEvent(String paymentId, String eventId, Type type, long amountMinor) {

    enum Type { AUTHORISED, CAPTURED, REFUNDED }

    String value() {
        return eventId + "," + type + "," + amountMinor;
    }

    /** Throws {@link IllegalArgumentException} for a value that is not a valid event (a poison message). */
    static PaymentEvent parse(String paymentId, String value) {
        if (value == null) {
            throw new IllegalArgumentException("empty value");
        }
        String[] parts = value.split(",", -1);
        if (parts.length != 3 || parts[0].isBlank()) {
            throw new IllegalArgumentException("expected eventId,type,amount but got '" + value + "'");
        }
        long amount;
        try {
            amount = Long.parseLong(parts[2]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("amount is not a number: '" + parts[2] + "'", e);
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be positive: " + amount);
        }
        return new PaymentEvent(paymentId, parts[0], Type.valueOf(parts[1]), amount);
    }
}
