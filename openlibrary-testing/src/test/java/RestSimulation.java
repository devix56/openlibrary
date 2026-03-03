import com.google.gson.Gson;
import de.hda.stdalacro.openlibrary.common.util.OpenLibJsonUtils;
import de.hda.stdalacro.openlibrary.common.util.OpenLibUuidUtils;
import de.hda.stdalacro.openlibrary.generated.model.CreateLoanDTO;
import de.hda.stdalacro.openlibrary.generated.model.CreateUserDTO;
import io.gatling.javaapi.core.ChainBuilder;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

public class RestSimulation extends Simulation {

    private final SimulationConfig simulationConfig = new SimulationConfig();
    private final Gson gson = OpenLibJsonUtils.gson();

    // -----------------------
    // CHAINS
    // -----------------------
    private final ChainBuilder getBooks =
            exec(
                    http("Get all books")
                            .get("/books")
                            .check(
                                    status().is(200),
                                    jsonPath("$").ofList().saveAs("books")
                            )
            );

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
                final List<Map<String, Object>> books = session.getList("books");

                if (books.isEmpty()) {
                    System.out.println("books is empty");
                    return session.markAsFailed();
                }

                final Map<String, Object> randomBook =
                        books.get((int) (Math.random() * books.size()));

                return session
                        .set("bookId", String.valueOf(randomBook.get("id")))
                        .set("userId", session.get("userId"));
            })
            .exec(session -> {
                final CreateLoanDTO loanDTO = new CreateLoanDTO()
                        .userId(Objects.requireNonNull(session.get("userId")))
                        .bookId(Objects.requireNonNull(session.get("bookId")));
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

    private final ChainBuilder returnLoan =
            exec(
                    http("Return loan")
                            .post("/return/#{loanId}")
                            .check(
                                    status().is(200),
                                    jsonPath("$.status").is("RETURNED")
                            )
            );

    // -----------------------
    // SCENARIOS
    // -----------------------

    // Borrower scenario
    private final ScenarioBuilder borrowerScenario =
            scenario("Borrowers")     // finite, predictable load
                    .exec(createUser).exitHereIfFailed()
                    .exec(getBooks).exitHereIfFailed()
                    .exec(loanBook).exitHereIfFailed()
                    .exec(returnLoan).exitHereIfFailed()
    ;

    // -----------------------
    // SETUP
    // -----------------------
    {
        setUp(
            borrowerScenario.injectClosed(
                    //simulationConfig.getRampUpLoad(),  // ramp-up
                    simulationConfig.getSteadyLoad()  // peak
                    //simulationConfig.getRampDownLoad() // ramp-down
            )
        )
                .protocols(simulationConfig.getHttpProtocol())
                .maxDuration(simulationConfig.getTestDuration());
    }
}