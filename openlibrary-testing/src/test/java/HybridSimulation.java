import com.google.gson.Gson;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaEvents;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaMessage;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaTopics;
import de.hda.stdalacro.openlibrary.common.util.OpenLibJsonUtils;
import de.hda.stdalacro.openlibrary.common.util.OpenLibUuidUtils;
import de.hda.stdalacro.openlibrary.generated.model.BookDTO;
import de.hda.stdalacro.openlibrary.generated.model.CreateLoanDTO;
import de.hda.stdalacro.openlibrary.generated.model.CreateUserDTO;
import io.gatling.javaapi.core.ChainBuilder;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.galaxio.gatling.kafka.javaapi.protocol.KafkaProtocolBuilderNew;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;
import static org.galaxio.gatling.kafka.javaapi.KafkaDsl.kafka;

public class HybridSimulation extends Simulation {

    private SimulationConfig simulationConfig = new SimulationConfig();
    private final Gson gson = OpenLibJsonUtils.gson();
    private final boolean printDebug = false;

    // -----------------------
    // CHAINS
    // -----------------------

    // REST
    private final ChainBuilder createUser =
            exec(session -> {
                final String uuid = OpenLibUuidUtils.generateUuid();
                final CreateUserDTO createUserDTO = new CreateUserDTO()
                        .name("user-" + uuid)
                        .email("user-" + uuid + "@mail.com")
                        .password(uuid);
                return session.set("userJson", gson.toJson(createUserDTO));
            })
                    .exec(
                            http("Create user")
                                    .post("/users")
                                    .body(StringBody("#{userJson}"))
                                    .check(
                                            status().is(201),
                                            jsonPath("$.id").saveAs("userId")
                                    )
                    );

    private final ChainBuilder loanBook =
                exec(session -> {
                        final CreateLoanDTO loanDTO = new CreateLoanDTO()
                                .userId(Objects.requireNonNull(session.get("userId")))
                                .bookId(Objects.requireNonNull(session.get("randomBookId")));
                        return session.set("loanJson", gson.toJson(loanDTO));
                    })
                    .exec(
                            http("Loan book")
                                    .post("/loan")
                                    .body(StringBody("#{loanJson}"))
                                    .check(
                                            status().is(201),
                                            jsonPath("$.id").saveAs("loanId")
                                    )
                    );

    private final ChainBuilder returnBook =
            exec(
                    http("Return Book")
                            .post("/return/#{loanId}")
                            .check(
                                    status().is(200),
                                    jsonPath("$.status").is("RETURNED")
                            )
            );

    // -----------------------
    // BOOK
    // -----------------------
    private final ChainBuilder fetchAvailableBooks = exec(session -> {

        // Single consumer per scenario (temporary, closed) to fetch available books
        final String groupId = "vu-book-group-" + session.userId();

        try (KafkaConsumer<String, String> consumer = BookSimulationConsumer.createConsumer(
                simulationConfig.getKafkaBootstrapServer(),
                groupId
        )) {

            consumer.subscribe(Collections.singletonList(OpenLibKafkaTopics.BOOK_EVENTS));

            // Poll a single batch (max 10s) instead of looping endlessly
            final long timeout = System.currentTimeMillis() + 10_000;
            List<String> bookIds = null;

            while (System.currentTimeMillis() < timeout) {
                final var records = consumer.poll(Duration.ofMillis(500));
                for (ConsumerRecord<String, String> record : records) {

                    final OpenLibKafkaMessage msg = gson.fromJson(record.value(), OpenLibKafkaMessage.class);

                    if (OpenLibKafkaEvents.BooksAvailabilityUpdated.name().equals(msg.messageType())) {
                        // Extract only IDs, not full DTOs
                        bookIds = OpenLibJsonUtils.fromJsonToList(msg.payload(), BookDTO.class, gson)
                                .stream()
                                .map(BookDTO::getId)
                                .toList();
                        break;
                    }
                }
                if (bookIds != null) break;
            }

            if (bookIds == null || bookIds.isEmpty()) {
                consumer.close();
                return session.markAsFailed();
            }

            consumer.close();
            return session.set("bookIds", bookIds);

        } catch (Exception e) {
            e.printStackTrace();
            return session.markAsFailed();
        }
    });

    private final ChainBuilder selectRandomBook = exec(session -> {

        final List<String> bookIds = session.getList("bookIds");

        if (bookIds.isEmpty()) {
            System.out.println("No books left to claim!");
            return session.markAsFailed();
        }

        final String randomBookId = bookIds.get((int) (Math.random() * bookIds.size()));
        if(printDebug) {
            System.out.println("VU " + session.userId() + " claimed book ID: " + randomBookId);
        }

        return session.set("randomBookId", randomBookId);
    });

    // -----------------------
    // SCENARIOS
    // -----------------------
    // Borrower scenario
    private final ScenarioBuilder borrowerScenario =
            scenario("Borrowers")
                    .exec(createUser).exitHereIfFailed()
                    .exec(fetchAvailableBooks).exitHereIfFailed()
                    .exec(selectRandomBook).exitHereIfFailed()
                    .exec(loanBook).exitHereIfFailed()
                    .exec(returnBook).exitHereIfFailed();

    // -----------------------
    // SETUP
    // -----------------------
    {
        System.out.println("Using kafka bootstrap server: " + simulationConfig.getKafkaBootstrapServer());

        setUp(
                borrowerScenario.injectClosed(
                        //simulationConfig.getRampUpLoad(),  // ramp-up
                        simulationConfig.getSteadyLoad()  // peak
                        //simulationConfig.getRampDownLoad() // ramp-down
                )
        )
                .protocols(simulationConfig.getHttpProtocol(), simulationConfig.getKafkaProtocol())
                .maxDuration(simulationConfig.getTestDuration());
    }
}
