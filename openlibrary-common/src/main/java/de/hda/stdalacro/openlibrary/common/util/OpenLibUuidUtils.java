package de.hda.stdalacro.openlibrary.common.util;

import lombok.experimental.UtilityClass;

@UtilityClass
public class OpenLibUuidUtils {

    public String generateUuid() {
        return java.util.UUID.randomUUID().toString();
    }
}
