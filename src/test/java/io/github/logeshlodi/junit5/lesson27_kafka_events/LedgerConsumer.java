package io.github.logeshlodi.junit5.lesson27_kafka_events;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.errors.WakeupException;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

/**
 * The code under test: reads payment events and applies them to a {@link Ledger}.
 *
 * <ul>
 *   <li>Offsets are committed after the records are processed ({@code enable.auto.commit=false}),
 *       so a crash replays records rather than losing them: at-least-once delivery.</li>
 *   <li>A record that cannot be parsed is not retried for ever (that would block the partition). It
 *       goes to the dead-letter topic with the reason in a header, and the consumer moves on.</li>
 * </ul>
 */
final class LedgerConsumer implements AutoCloseable {

    static final String ERROR_HEADER = "x-error";

    private final KafkaConsumer<String, String> consumer;
    private final KafkaProducer<String, String> deadLetters;
    private final String deadLetterTopic;
    private final Ledger ledger;
    private final AtomicBoolean running = new AtomicBoolean(true);
    private final Thread thread;

    LedgerConsumer(String bootstrapServers, String topic, String groupId, Ledger ledger) {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        this.consumer = new KafkaConsumer<>(props);

        Properties dlq = new Properties();
        dlq.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        dlq.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        dlq.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        this.deadLetters = new KafkaProducer<>(dlq);
        this.deadLetterTopic = topic + ".dlq";
        this.ledger = ledger;

        consumer.subscribe(List.of(topic));
        this.thread = new Thread(this::run, "ledger-consumer-" + groupId);
        thread.setDaemon(true);
        thread.start();
    }

    private void run() {
        try {
            while (running.get()) {
                var records = consumer.poll(Duration.ofMillis(200));
                for (ConsumerRecord<String, String> record : records) {
                    handle(record);
                }
                if (!records.isEmpty()) {
                    deadLetters.flush();
                    consumer.commitSync();
                }
            }
        } catch (WakeupException e) {
            // close() was called
        } finally {
            consumer.close();
        }
    }

    private void handle(ConsumerRecord<String, String> record) {
        try {
            ledger.apply(PaymentEvent.parse(record.key(), record.value()));
        } catch (IllegalArgumentException e) {
            var dead = new ProducerRecord<>(deadLetterTopic, record.key(), record.value());
            dead.headers().add(ERROR_HEADER, e.getMessage().getBytes(StandardCharsets.UTF_8));
            dead.headers().add("x-original-offset", String.valueOf(record.offset()).getBytes(StandardCharsets.UTF_8));
            deadLetters.send(dead);
        }
    }

    @Override
    public void close() throws InterruptedException {
        running.set(false);
        consumer.wakeup();
        thread.join(10_000);
        deadLetters.close();
    }
}
