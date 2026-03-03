import com.google.gson.Gson;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaCommands;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaEvents;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaMessage;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaTopics;
import de.hda.stdalacro.openlibrary.common.util.OpenLibJsonUtils;
import de.hda.stdalacro.openlibrary.common.util.OpenLibUuidUtils;
import de.hda.stdalacro.openlibrary.generated.model.*;
import io.gatling.core.stats.StatsEngine;
import io.gatling.javaapi.core.ChainBuilder;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.Serdes;
import org.galaxio.gatling.kafka.javaapi.request.expressions.ExpressionBuilder;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static io.gatling.javaapi.core.CoreDsl.*;
import static org.galaxio.gatling.kafka.javaapi.KafkaDsl.kafka;

public class EdaSimulation extends Simulation {

    private final Gson gson = OpenLibJsonUtils.gson();
    private final SimulationConfig simulationConfig = new SimulationConfig();
    private final boolean printDebug = false;

    // -----------------------
    // USER
    // -----------------------
    private ExpressionBuilder<String> generateCreateUserMessage() {
        return new ExpressionBuilder<>(
                session -> {
                    final String uuid = OpenLibUuidUtils.generateUuid();

                    return gson.toJson(
                            new OpenLibKafkaMessage(
                                    Objects.requireNonNull(session.get("clientId")),
                                    null,
                                    OpenLibKafkaCommands.CreateUser.name(),
                                    gson.toJson(
                                            new CreateUserDTO()
                                                    .name("user-" + uuid)
                                                    .email("user-" + uuid + "@mail.com")
                                                    .password(uuid)
                                    )
                            )
                    );
                },
                String.class,
                Serdes.String()
        ) {};
    }

    private final ChainBuilder createUser = exec(session -> {
        // Generate a unique key for this request
        final String createUserRequestKey = OpenLibUuidUtils.generateUuid();
        session = session.set("createUserRequestKey", createUserRequestKey);
        if(printDebug) {
            System.out.println("VU " + session.userId() + " sending CreateUser request with key: " + createUserRequestKey);
        }
        return session;
    })
            .exec(
                    kafka("Create user")
                            .requestReply()
                            .requestTopic(OpenLibKafkaTopics.USER_COMMANDS)
                            .replyTopic(OpenLibKafkaTopics.USER_EVENTS)
                            .send("#{createUserRequestKey}", generateCreateUserMessage())
                            .check(
                                    jsonPath("$.targetClientId").isEL("#{clientId}"),
                                    jsonPath("$.messageType").is(OpenLibKafkaEvents.UserCreated.name()),
                                    bodyString().saveAs("createUserReply")
                            )
            )
            .exec(session -> {
                // Log the received reply for debugging
                if(printDebug) {
                    System.out.println("VU " + session.userId() + " received reply: " + session.getString("createUserReply"));
                }

                final OpenLibKafkaMessage reply = gson.fromJson(session.getString("createUserReply"), OpenLibKafkaMessage.class);
                final UserDTO userDTO = gson.fromJson(Objects.requireNonNull(reply).payload(), UserDTO.class);

                if(printDebug) {
                    System.out.println("VU " + session.userId() + " received UserDTO: " + userDTO);
                }

                return session.set("userId", userDTO.getId());
            });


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
    // LOAN
    // -----------------------
    private ExpressionBuilder<String> generateCreateLoanMessage() {
        return new ExpressionBuilder<>(
                session -> gson.toJson(
                        new OpenLibKafkaMessage(
                                Objects.requireNonNull(session.get("clientId")),
                                null,
                                OpenLibKafkaCommands.CreateLoan.name(),
                                gson.toJson(
                                        new CreateLoanDTO()
                                                .userId(session.getString("userId"))
                                                .bookId(session.getString("randomBookId"))
                                )
                        )
                ),
                String.class,
                Serdes.String()
        ) {};
    }

    private ExpressionBuilder<String> generateReturnLoanMessage() {
        return new ExpressionBuilder<>(
                session -> gson.toJson(
                        new OpenLibKafkaMessage(
                                Objects.requireNonNull(session.get("clientId")),
                                null,
                                OpenLibKafkaCommands.ReturnLoan.name(),
                                Objects.requireNonNull(session.getString("loanId"))
                        )
                ),
                String.class,
                Serdes.String()
        ) {};
    }

    private final ChainBuilder loanBook = exec(session -> {
        final String loanBookRequestKey = OpenLibUuidUtils.generateUuid();
        session = session.set("loanBookRequestKey", loanBookRequestKey);
        //System.out.println("VU " + session.userId() + " sending CreateLoan request with key: " + loanBookRequestKey);
        return session;
    })
            .exec(
                    kafka("Create loan")
                            .requestReply()
                            .requestTopic(OpenLibKafkaTopics.LOAN_COMMANDS)
                            .replyTopic(OpenLibKafkaTopics.LOAN_EVENTS)
                            .send("#{loanBookRequestKey}", generateCreateLoanMessage())
                            .check(
                                    jsonPath("$.targetClientId").isEL("#{clientId}"),
                                    jsonPath("$.messageType").is(OpenLibKafkaEvents.LoanCreated.name()),
                                    bodyString().saveAs("createLoanReply")
                            )
            )
            .exec(session -> {
                // Log the received reply for debugging
                if(printDebug) {
                    System.out.println("VU " + session.userId() + " received reply: " + session.getString("createLoanReply"));
                }

                final OpenLibKafkaMessage reply = gson.fromJson(session.getString("createLoanReply"), OpenLibKafkaMessage.class);
                final LoanDTO loanDTO = gson.fromJson(Objects.requireNonNull(reply).payload(), LoanDTO.class);

                if(printDebug) {
                    System.out.println("VU " + session.userId() + " received LoanDTO: " + loanDTO);
                }

                return session.set("loanId", loanDTO.getId());
            });

    private final ChainBuilder returnBook = exec(session -> {
        final String returnBookRequestKey = OpenLibUuidUtils.generateUuid();
        session = session.set("returnBookRequestKey", returnBookRequestKey);
        if(printDebug) {
            System.out.println("VU " + session.userId() + " sending ReturnLoan request with key: " + returnBookRequestKey);
        }
        return session;
    })
            .exec(
                    kafka("Return loan")
                            .requestReply()
                            .requestTopic(OpenLibKafkaTopics.LOAN_COMMANDS)
                            .replyTopic(OpenLibKafkaTopics.LOAN_EVENTS)
                            .send("#{returnBookRequestKey}", generateReturnLoanMessage())
                            .check(
                                    jsonPath("$.targetClientId").isEL("#{clientId}"),
                                    jsonPath("$.messageType").is(OpenLibKafkaEvents.LoanReturned.name()),
                                    bodyString().saveAs("returnLoanReply")
                            )
            )
            .exec(session -> {
                // Log the received reply for debugging
                if(printDebug) {
                    System.out.println("VU " + session.userId() + " received reply: " + session.getString("returnLoanReply"));
                    final OpenLibKafkaMessage reply = gson.fromJson(session.getString("returnLoanReply"), OpenLibKafkaMessage.class);
                    final LoanDTO loanDTO = gson.fromJson(Objects.requireNonNull(reply).payload(), LoanDTO.class);
                    System.out.println("VU " + session.userId() + " received LoanDTO: " + loanDTO);
                }
                return session;
            });

    // Borrower scenario
    private final ScenarioBuilder borrowerScenario = scenario("Borrowers")
                        .exec(session -> session.set("clientId", OpenLibUuidUtils.generateUuid())).exitHereIfFailed()
                        .exec(createUser).exitHereIfFailed()
                        .exec(fetchAvailableBooks).exitHereIfFailed()
                        .exec(selectRandomBook).exitHereIfFailed()
                        .exec(loanBook).exitHereIfFailed()
                        .exec(returnBook).exitHereIfFailed();

    // -----------------------
    // SETUP
    // -----------------------
    {
        setUp(
            borrowerScenario.injectClosed(
                    //simulationConfig.getRampUpLoad(),    // ramp-up
                    simulationConfig.getSteadyLoad()    // peak
                    //simulationConfig.getRampDownLoad()   // ramp-down
            )
        )
                .protocols(simulationConfig.getKafkaProtocol())
                .maxDuration(simulationConfig.getTestDuration());
    }
}
