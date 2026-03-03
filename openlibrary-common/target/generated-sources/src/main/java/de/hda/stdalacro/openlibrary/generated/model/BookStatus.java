package de.hda.stdalacro.openlibrary.generated.model;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonValue;
import org.openapitools.jackson.nullable.JsonNullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Gets or Sets BookStatus
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-02-23T18:07:34.911225+01:00[Europe/Berlin]", comments = "Generator version: 7.17.0")
public enum BookStatus {
  
  AVAILABLE("AVAILABLE"),
  
  LOANED("LOANED");

  private final String value;

  BookStatus(String value) {
    this.value = value;
  }

  @JsonValue
  public String getValue() {
    return value;
  }

  @Override
  public String toString() {
    return String.valueOf(value);
  }

  @JsonCreator
  public static BookStatus fromValue(String value) {
    for (BookStatus b : BookStatus.values()) {
      if (b.value.equals(value)) {
        return b;
      }
    }
    throw new IllegalArgumentException("Unexpected value '" + value + "'");
  }
}

