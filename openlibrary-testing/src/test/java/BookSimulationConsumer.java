import jakarta.annotation.Nonnull;
import org.apache.kafka.clients.consumer.KafkaConsumer;

import java.util.Properties;

public class BookSimulationConsumer {

    @Nonnull
    public static KafkaConsumer<String, String> createConsumer(String bootstrapServers, String groupId) {
        Properties props = new Properties();
        props.put("bootstrap.servers", bootstrapServers);
        props.put("group.id", groupId); // unique per VU
        props.put("key.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        props.put("value.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        props.put("auto.offset.reset", "earliest"); // read old messages if offsets missing
        return new KafkaConsumer<>(props);
    }
}
