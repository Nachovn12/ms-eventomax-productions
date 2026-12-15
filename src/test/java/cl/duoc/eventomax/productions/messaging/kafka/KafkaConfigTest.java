package cl.duoc.eventomax.productions.messaging.kafka;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class KafkaConfigTest {

    @Test
    void exposesOnlyProducerBeansAndPreservesIdempotentSettings() {
        assertThat(KafkaConfig.class.isAnnotationPresent(EnableKafka.class)).isTrue();

        var methodNames = Arrays.stream(KafkaConfig.class.getDeclaredMethods())
                .map(java.lang.reflect.Method::getName)
                .toList();
        assertThat(methodNames).contains("producerFactory", "kafkaTemplate");
        assertThat(methodNames).doesNotContain("consumerFactory", "kafkaListenerContainerFactory");
        assertThat(Arrays.stream(KafkaConfig.class.getDeclaredMethods())
                .map(java.lang.reflect.Method::getReturnType))
                .doesNotContain(ConsumerFactory.class, ConcurrentKafkaListenerContainerFactory.class);

        KafkaConfig config = new KafkaConfig();
        ReflectionTestUtils.setField(config, "bootstrapServers", "localhost:9092");

        ProducerFactory<String, String> producerFactory = config.producerFactory();
        Map<String, Object> props = producerFactory.getConfigurationProperties();
        assertThat(props.get(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG)).isEqualTo("localhost:9092");
        assertThat(props.get(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG)).isEqualTo(StringSerializer.class);
        assertThat(props.get(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG)).isEqualTo(StringSerializer.class);
        assertThat(props.get(ProducerConfig.ACKS_CONFIG)).isEqualTo("all");
        assertThat(props.get(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG)).isEqualTo(true);
        assertThat(props.get(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION)).isEqualTo(1);

        KafkaTemplate<String, String> template = config.kafkaTemplate();
        assertThat(template).isNotNull();
    }
}
