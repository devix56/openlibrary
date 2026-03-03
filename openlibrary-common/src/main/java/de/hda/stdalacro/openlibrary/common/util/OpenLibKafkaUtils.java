package de.hda.stdalacro.openlibrary.common.util;

import de.hda.stdalacro.openlibrary.common.eda.OpenLibKafkaMessage;
import jakarta.annotation.Nonnull;
import lombok.experimental.UtilityClass;

import java.util.Objects;

@UtilityClass
public class OpenLibKafkaUtils {

    public boolean isMessageRelevantToThisClient(@Nonnull final OpenLibKafkaMessage kafkaMessage,
                                                 @Nonnull final String ownClientId) {
        return Objects.nonNull(kafkaMessage.targetClientId()) &&
                Objects.equals(kafkaMessage.targetClientId(), ownClientId);
    }

}
