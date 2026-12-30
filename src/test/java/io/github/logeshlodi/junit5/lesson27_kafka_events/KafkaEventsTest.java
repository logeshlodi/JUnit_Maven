package io.github.logeshlodi.junit5.lesson27_kafka_events;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

import io.github.logeshlodi.junit5.lesson27_kafka_events.PaymentEvent.Type;

/**
 * {@link LedgerConsumer} against a real Kafka broker in Docker.
 *
 * <ul>
 *   <li>{@code apache/kafka-native} is the official Kafka image built with GraalVM: it starts in about
 *       a second, which matters when every build starts a broker. The tag is fixed.</li>
 *   <li>Each test makes its own topic and consumer group (random names), so tests never see each
 *       other's events and can run in any order.</li>
 *   <li>Nothing sleeps. Consuming is asynchronous, so each check uses Awaitility: poll the condition
 *       until it holds or the timeout fails the test with the last value seen.</li>
 * </ul>
 */
@Testcontainers(disabledWithoutDocker = true)
@Tag("docker")
@DisplayName("Topic 27: payment events on a real Kafka broker (Testcontainers)")
class KafkaEventsTest {

    @Container
    static final KafkaContainer KAFKA = new KafkaContainer(DockerImageName.parse("apache/kafka-native:4.1.1"));

    private static final Duration WAIT = Duration.ofSeconds(20);

    String topic;
    String group;
    Ledger ledger;
    PaymentEventProducer producer;
    LedgerConsumer consumer;

    @BeforeEach
    void newTopic() throws Exception {
        topic = "payments.events." + UUID.randomUUID();
        group = "ledger-" + UUID.randomUUID();
        // Three partitions, so ordering really depends on the key and not on there being one partition.
        try (Admin admin = Admin.create(Map.of(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers()))) {
            admin.createTopics(List.of(new NewTopic(topic, 3, (short) 1), new NewTopic(topic + ".dlq", 1, (short) 1)))
                    .all().get();
        }
        ledger = new Ledger();
        producer = new PaymentEventProducer(KAFKA.getBootstrapServers(), topic);
    }

    @AfterEach
    void stop() throws Exception {
        producer.close();
        if (consumer != null) {
            consumer.close();
        }
    }

    private LedgerConsumer startConsumer() {
        return new LedgerConsumer(KAFKA.getBootstrapServers(), topic, group, ledger);
    }

    private static PaymentEvent event(String paymentId, Type type, long amount) {
        return new PaymentEvent(paymentId, UUID.randomUUID().toString(), type, amount);
    }

    @Test
    @DisplayName("events with the same key go to one partition and are consumed in the order sent")
    void orderIsKeptPerPayment() {
        consumer = startConsumer();
        List<Integer> partitionsOfA = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            partitionsOfA.add(producer.publish(event("pay-A", Type.AUTHORISED, 100)).partition());
            producer.publish(event("pay-B", Type.AUTHORISED, 100));
            partitionsOfA.add(producer.publish(event("pay-A", Type.CAPTURED, 100)).partition());
            producer.publish(event("pay-B", Type.CAPTURED, 100));
        }

        assertThat(partitionsOfA).as("every pay-A event on the same partition").containsOnly(partitionsOfA.get(0));
        await().atMost(WAIT).untilAsserted(() -> assertThat(ledger.applied()).isEqualTo(20));
        assertThat(ledger.history("pay-A"))
                .containsExactly(Type.AUTHORISED, Type.CAPTURED, Type.AUTHORISED, Type.CAPTURED, Type.AUTHORISED,
                        Type.CAPTURED, Type.AUTHORISED, Type.CAPTURED, Type.AUTHORISED, Type.CAPTURED);
        assertThat(ledger.captured("pay-A")).isEqualTo(500);
    }

    @Test
    @DisplayName("a redelivered event (same event id) is applied once")
    void duplicatesAreIgnored() {
        consumer = startConsumer();
        PaymentEvent capture = event("pay-C", Type.CAPTURED, 2599);

        producer.publish(capture);
        producer.publish(capture);
        producer.publish(event("pay-C", Type.REFUNDED, 599));

        await().atMost(WAIT).untilAsserted(() -> assertThat(ledger.duplicates()).isEqualTo(1));
        await().atMost(WAIT).untilAsserted(() -> assertThat(ledger.captured("pay-C")).isEqualTo(2000));
    }

    @Test
    @DisplayName("a poison message goes to the dead-letter topic with the reason, and later events still flow")
    void poisonMessageGoesToDeadLetterTopic() {
        consumer = startConsumer();

        producer.send("pay-D", "not,an,event");
        producer.send("pay-D", "e-neg,CAPTURED,-5");
        producer.publish(event("pay-D", Type.CAPTURED, 700));

        await().atMost(WAIT).untilAsserted(() -> assertThat(ledger.captured("pay-D")).isEqualTo(700));
        List<ConsumerRecord<String, String>> dead = readAll(topic + ".dlq", 2);
        assertThat(dead).extracting(ConsumerRecord::value).containsExactly("not,an,event", "e-neg,CAPTURED,-5");
        assertThat(header(dead.get(0), LedgerConsumer.ERROR_HEADER)).contains("amount is not a number");
        assertThat(header(dead.get(1), LedgerConsumer.ERROR_HEADER)).contains("must be positive");
    }

    @Test
    @DisplayName("after a restart the consumer resumes from its committed offset: nothing lost, nothing repeated")
    void restartResumesFromCommittedOffset() throws InterruptedException {
        consumer = startConsumer();
        for (int i = 0; i < 3; i++) {
            producer.publish(event("pay-E", Type.CAPTURED, 100));
        }
        await().atMost(WAIT).untilAsserted(() -> assertThat(ledger.applied()).isEqualTo(3));
        consumer.close();

        // Published while no consumer is running.
        producer.publish(event("pay-E", Type.CAPTURED, 100));
        producer.publish(event("pay-E", Type.CAPTURED, 100));
        consumer = startConsumer();

        await().atMost(WAIT).untilAsserted(() -> assertThat(ledger.applied()).isEqualTo(5));
        assertThat(ledger.duplicates()).as("no event was read twice").isZero();
        assertThat(ledger.captured("pay-E")).isEqualTo(500);
    }

    @Test
    @DisplayName("the producer waits for the broker's acknowledgement and gets an offset back")
    void sendIsAcknowledged() {
        RecordMetadata first = producer.publish(event("pay-F", Type.AUTHORISED, 100));
        RecordMetadata second = producer.publish(event("pay-F", Type.CAPTURED, 100));

        assertThat(second.partition()).isEqualTo(first.partition());
        assertThat(second.offset()).isEqualTo(first.offset() + 1);
    }

    /** A plain consumer that reads a topic from the start, for checking what the code under test wrote. */
    private static List<ConsumerRecord<String, String>> readAll(String topic, int expected) {
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers());
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "checker-" + UUID.randomUUID());
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        List<ConsumerRecord<String, String>> records = new ArrayList<>();
        try (KafkaConsumer<String, String> checker = new KafkaConsumer<>(props)) {
            checker.subscribe(List.of(topic));
            await().atMost(WAIT).until(() -> {
                checker.poll(Duration.ofMillis(200)).forEach(records::add);
                return records.size() >= expected;
            });
        }
        return records;
    }

    private static String header(ConsumerRecord<String, String> record, String name) {
        var header = record.headers().lastHeader(name);
        return header == null ? null : new String(header.value(), StandardCharsets.UTF_8);
    }
}
