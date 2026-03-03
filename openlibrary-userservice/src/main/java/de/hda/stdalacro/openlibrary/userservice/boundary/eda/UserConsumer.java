package de.hda.stdalacro.openlibrary.userservice.boundary.eda;

import com.google.gson.Gson;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaCommands;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaMessage;
import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaTopics;
import de.hda.stdalacro.openlibrary.generated.model.CreateUserDTO;
import de.hda.stdalacro.openlibrary.generated.model.UserDTO;
import de.hda.stdalacro.openlibrary.userservice.entity.UserBE;
import de.hda.stdalacro.openlibrary.userservice.entity.UserRepo;
import de.hda.stdalacro.openlibrary.userservice.mapper.UserMapper;
import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Objects;

@ConditionalOnProperty(prefix = "app.kafka", name = "enabled", havingValue = "true")
@Component
@RequiredArgsConstructor
@Slf4j
public class UserConsumer {

    private final Gson gson;

    private final UserProducer userProducer;
    private final UserRepo userRepo;
    private final UserMapper userMapper;

    @KafkaListener(topics = OpenLibKafkaTopics.USER_COMMANDS)
    public void receiveKafkaMessage(@Nonnull final ConsumerRecord<String, String> message) {
        log.info("Received message in {} with key {}", getClass().getName(), message.key());
        final OpenLibKafkaMessage receivedMessage = gson.fromJson(message.value(), OpenLibKafkaMessage.class);

        if(Objects.equals(receivedMessage.messageType(), OpenLibKafkaCommands.CreateUser.name())) {
            processCreateUserMsg(receivedMessage, message.key());
        }
    }

    private void processCreateUserMsg(@Nonnull final OpenLibKafkaMessage message, @Nonnull final String msgKey) {
        log.info("Received message to create user");

        final CreateUserDTO createUserDTO = gson.fromJson(message.payload(), CreateUserDTO.class);
        final UserDTO createdUser = createUser(createUserDTO);

        userProducer.sendCreatedUserResponseMsg(createdUser, message.sourceClientId(), msgKey);
    }

    @Nonnull
    private UserDTO createUser(@Nonnull final CreateUserDTO createUserDTO) {
        final UserBE createdUser = userRepo.save(userMapper.mapToBE(createUserDTO));
        log.info("Created user with id {} ", createdUser.getId());
        return userMapper.mapToDTO(createdUser);
    }
}
