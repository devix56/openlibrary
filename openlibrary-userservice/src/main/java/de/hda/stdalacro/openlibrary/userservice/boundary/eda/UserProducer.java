package de.hda.stdalacro.openlibrary.userservice.boundary.eda;

import com.google.gson.Gson;
import de.hda.stdalacro.openlibrary.common.eda.GeneralKafkaProducer;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaEvents;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaMessage;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaTopics;
import de.hda.stdalacro.openlibrary.common.util.OpenLibUuidUtils;
import de.hda.stdalacro.openlibrary.generated.model.UserDTO;
import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@ConditionalOnProperty(prefix = "app.kafka", name = "enabled", havingValue = "true")
@Component
@Slf4j
@RequiredArgsConstructor
public class UserProducer {

    private static final String CLIENT_ID = OpenLibUuidUtils.generateUuid();

    private final GeneralKafkaProducer generalKafkaProducer;
    private final Gson gson;

    public void sendCreatedUserResponseMsg(@Nonnull final UserDTO userDTO, @Nonnull final String targetClientId,
                                           @Nonnull final String msgKey) {
        final OpenLibKafkaMessage message = OpenLibKafkaMessage.builder()
                .messageType(OpenLibKafkaEvents.UserCreated.name())
                .payload(gson.toJson(userDTO))
                .sourceClientId(CLIENT_ID)
                .targetClientId(targetClientId)
                .build();
        generalKafkaProducer.sendMessage(OpenLibKafkaTopics.USER_EVENTS, msgKey, message);
    }
}
