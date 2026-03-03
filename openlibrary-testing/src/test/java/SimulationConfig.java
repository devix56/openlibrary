import io.gatling.javaapi.core.ClosedInjectionStep;
import io.gatling.javaapi.http.HttpProtocolBuilder;
import lombok.Getter;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.galaxio.gatling.kafka.javaapi.protocol.KafkaProtocolBuilderNew;

import java.time.Duration;
import java.util.Map;

import static io.gatling.javaapi.core.CoreDsl.constantConcurrentUsers;
import static io.gatling.javaapi.core.CoreDsl.rampConcurrentUsers;
import static io.gatling.javaapi.http.HttpDsl.http;
import static org.galaxio.gatling.kafka.javaapi.KafkaDsl.kafka;

@Getter
public class SimulationConfig {

    // Test duration configurations
    private final Duration rampUpDuration = Duration.ofMinutes(1);
    private final Duration rampDownDuration = Duration.ofMinutes(1);
    private final Duration steadyLoadDuration = Duration.ofMinutes(5);
    private final Duration testDuration = rampUpDuration.plus(steadyLoadDuration).plus(rampDownDuration);

    // Test users configurations
    private final int initialUsers = 5;
    private final int maxUsers = 100    ;

    private final ClosedInjectionStep rampUpLoad = rampConcurrentUsers(initialUsers)
            .to(maxUsers)
            .during(rampUpDuration);
    private final ClosedInjectionStep steadyLoad = constantConcurrentUsers(maxUsers)
            .during(steadyLoadDuration);
    private final ClosedInjectionStep rampDownLoad = rampConcurrentUsers(maxUsers)
            .to(initialUsers)
            .during(rampDownDuration);

    // REST, Kafka configurations
    private final String baseUrl = "http://ac00d14ca82eb4bdfbce8efbc83d9af2-348843957.eu-central-1.elb.amazonaws.com:8080";

    // TODO ALWAYS CHANGE WHEN RESTARTING THE SERVICE
    private final String kafkaBootstrapServer = "a724dff4ccd2644f6988fc1063415229-1421265594.eu-central-1.elb.amazonaws.com:9094";

    private final HttpProtocolBuilder httpProtocol =
            http.baseUrl(baseUrl)
                    .contentTypeHeader("application/json");

    private final KafkaProtocolBuilderNew kafkaProtocol = kafka()
            .requestReply()
            .producerSettings(
                    Map.of(
                            ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaBootstrapServer,
                            //ProducerConfig.CLIENT_DNS_LOOKUP_CONFIG, "resolve_canonical_bootstrap_servers_only",
                            ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringSerializer",
                            ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringSerializer"
                    )
            )
            .consumeSettings(
                    Map.of(
                            ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaBootstrapServer,
                            //ConsumerConfig.CLIENT_DNS_LOOKUP_CONFIG, "resolve_canonical_bootstrap_servers_only",
                            ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer",
                            ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer",
                            ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest"
                    )
            )
            .withDefaultTimeout();
}
