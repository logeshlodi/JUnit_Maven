package io.github.logeshlodi.junit5.lesson27_kafka_events;

import java.util.Properties;
import java.util.concurrent.ExecutionException;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.StringSerializer;

/**
 * Publishes payment events keyed by payment id. The key decides the partition, and Kafka keeps order
 * only within a partition, so all events of one payment stay in order.
 *
 * <p>{@code acks=all} and {@code enable.idempotence=true}: the broker confirms once every in-sync
 * replica has the record, and a retried send is not written twice.
 */
final class PaymentEventProducer implements AutoCloseable {

    private final KafkaProducer<String, String> producer;
    private final String topic;

    PaymentEventProducer(String bootstrapServers, String topic) {
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, "true");
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        this.producer = new KafkaProducer<>(props);
        this.topic = topic;
    }

    RecordMetadata publish(PaymentEvent event) {
        return send(event.paymentId(), event.value());
    }

    /** Sends any value, so a test can publish a broken (poison) message. Waits for the broker's ack. */
    RecordMetadata send(String key, String value) {
        try {
            return producer.send(new ProducerRecord<>(topic, key, value)).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("send failed", e.getCause());
        }
    }

    @Override
    public void close() {
        producer.close();
    }
}
