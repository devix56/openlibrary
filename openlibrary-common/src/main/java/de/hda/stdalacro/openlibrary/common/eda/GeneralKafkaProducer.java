package de.hda.stdalacro.openlibrary.common.eda;

import com.google.gson.Gson;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@ConditionalOnProperty(prefix = "app.kafka", name = "enabled", havingValue = "true")
@Component
@Slf4j
@RequiredArgsConstructor
public class GeneralKafkaProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final Gson gson;
    private final ObservationRegistry observationRegistry;

    /**
     * Sends a message to the specified kafka topic with the given operation and payload.
     *
     * @param topic        a topic
     * @param kafkaMessage the kafka message to send
     */
    public void sendMessage(@Nonnull final String topic,
                            @Nonnull final String msgKey,
                            @Nonnull final OpenLibKafkaMessage kafkaMessage) {
        log.info("Sending message with operation: {}", kafkaMessage.messageType());

        final String messagePayload = gson.toJson(kafkaMessage);

        final ProducerRecord<String, String> message = new ProducerRecord<>(topic, msgKey, messagePayload);
        Observation.createNotStarted("kafka.send", observationRegistry)
                .lowCardinalityKeyValue("topic", topic)
                .observe(() -> {
                    kafkaTemplate.send(message);
                    kafkaTemplate.flush();
                });
    }
}
