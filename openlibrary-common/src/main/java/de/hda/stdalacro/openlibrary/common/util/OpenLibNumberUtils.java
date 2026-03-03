package de.hda.stdalacro.openlibrary.common.util;

import jakarta.annotation.Nonnull;
import lombok.experimental.UtilityClass;

import java.util.concurrent.ThreadLocalRandom;

@UtilityClass
public class OpenLibNumberUtils {

    public int getRandomIntInRange(@Nonnull final Integer max) {
        if(max == 0) {
            return 0;
        }

        return ThreadLocalRandom.current().nextInt(1, max);
    }
}
