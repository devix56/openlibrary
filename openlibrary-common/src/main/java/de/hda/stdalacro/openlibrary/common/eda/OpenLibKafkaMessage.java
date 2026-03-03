package de.hda.stdalacro.openlibrary.common.eda;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.Builder;

@Builder
public record OpenLibKafkaMessage(@Nonnull String sourceClientId, @Nullable String targetClientId,
                                  @Nonnull String messageType, @Nonnull String payload) {
}

