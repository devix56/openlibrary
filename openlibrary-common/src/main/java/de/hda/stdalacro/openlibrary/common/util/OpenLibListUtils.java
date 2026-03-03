package de.hda.stdalacro.openlibrary.common.util;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.experimental.UtilityClass;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@UtilityClass
public class OpenLibListUtils {

    @Nullable
    public <T> T getRandomElement(@Nonnull final List<T> list) {
        if (list.isEmpty()) {
            return null;
        }

        if(list.size() == 1) {
            return list.getFirst();
        }

        final int randomIndex = ThreadLocalRandom.current().nextInt(list.size() - 1);
        return list.get(randomIndex);
    }
}
