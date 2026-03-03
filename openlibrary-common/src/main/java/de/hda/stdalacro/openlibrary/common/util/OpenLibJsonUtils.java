package de.hda.stdalacro.openlibrary.common.util;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import jakarta.annotation.Nonnull;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.lang.reflect.Type;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Configuration
public class OpenLibJsonUtils {

    @Bean
    public static Gson gson() {
        return new GsonBuilder()
                .serializeNulls()
                .registerTypeAdapter(OffsetDateTime.class, new OffsetDateTimeAdapter())
                .create();
    }

    public static <T> List<T> fromJsonToList(@Nonnull final String json,
                                             @Nonnull final Class<T> elementType,
                                             @Nonnull final Gson gson) {
        final Type listType = TypeToken.getParameterized(List.class, elementType).getType();
        return gson.fromJson(json, listType);
    }
}

class OffsetDateTimeAdapter implements JsonSerializer<OffsetDateTime>, JsonDeserializer<OffsetDateTime> {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    @Override
    public JsonElement serialize(OffsetDateTime src, Type typeOfSrc, JsonSerializationContext context) {
        return new JsonPrimitive(src.format(formatter));
    }

    @Override
    public OffsetDateTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        return OffsetDateTime.parse(json.getAsString(), formatter);
    }
}