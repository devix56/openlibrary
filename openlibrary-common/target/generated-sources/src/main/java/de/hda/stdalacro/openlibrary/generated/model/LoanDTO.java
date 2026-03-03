package de.hda.stdalacro.openlibrary.generated.model;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import de.hda.stdalacro.openlibrary.generated.model.LoanStatus;
import java.time.OffsetDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.lang.Nullable;
import org.openapitools.jackson.nullable.JsonNullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * LoanDTO
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-02-23T18:07:34.911225+01:00[Europe/Berlin]", comments = "Generator version: 7.17.0")
public class LoanDTO {

  private String userId;

  private String bookId;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private @Nullable OffsetDateTime loanDate;

  private LoanStatus status;

  private String id;

  public LoanDTO() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public LoanDTO(String userId, String bookId, LoanStatus status, String id) {
    this.userId = userId;
    this.bookId = bookId;
    this.status = status;
    this.id = id;
  }

  public LoanDTO userId(String userId) {
    this.userId = userId;
    return this;
  }

  /**
   * Get userId
   * @return userId
   */
  @NotNull 
  @Schema(name = "userId", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("userId")
  public String getUserId() {
    return userId;
  }

  public void setUserId(String userId) {
    this.userId = userId;
  }

  public LoanDTO bookId(String bookId) {
    this.bookId = bookId;
    return this;
  }

  /**
   * Get bookId
   * @return bookId
   */
  @NotNull 
  @Schema(name = "bookId", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("bookId")
  public String getBookId() {
    return bookId;
  }

  public void setBookId(String bookId) {
    this.bookId = bookId;
  }

  public LoanDTO loanDate(@Nullable OffsetDateTime loanDate) {
    this.loanDate = loanDate;
    return this;
  }

  /**
   * Get loanDate
   * @return loanDate
   */
  @Valid 
  @Schema(name = "loanDate", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("loanDate")
  public @Nullable OffsetDateTime getLoanDate() {
    return loanDate;
  }

  public void setLoanDate(@Nullable OffsetDateTime loanDate) {
    this.loanDate = loanDate;
  }

  public LoanDTO status(LoanStatus status) {
    this.status = status;
    return this;
  }

  /**
   * Get status
   * @return status
   */
  @NotNull @Valid 
  @Schema(name = "status", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("status")
  public LoanStatus getStatus() {
    return status;
  }

  public void setStatus(LoanStatus status) {
    this.status = status;
  }

  public LoanDTO id(String id) {
    this.id = id;
    return this;
  }

  /**
   * Get id
   * @return id
   */
  @NotNull 
  @Schema(name = "id", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("id")
  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LoanDTO loanDTO = (LoanDTO) o;
    return Objects.equals(this.userId, loanDTO.userId) &&
        Objects.equals(this.bookId, loanDTO.bookId) &&
        Objects.equals(this.loanDate, loanDTO.loanDate) &&
        Objects.equals(this.status, loanDTO.status) &&
        Objects.equals(this.id, loanDTO.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(userId, bookId, loanDate, status, id);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class LoanDTO {\n");
    sb.append("    userId: ").append(toIndentedString(userId)).append("\n");
    sb.append("    bookId: ").append(toIndentedString(bookId)).append("\n");
    sb.append("    loanDate: ").append(toIndentedString(loanDate)).append("\n");
    sb.append("    status: ").append(toIndentedString(status)).append("\n");
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("}");
    return sb.toString();
  }

  /**
   * Convert the given object to string with each line indented by 4 spaces
   * (except the first line).
   */
  private String toIndentedString(Object o) {
    if (o == null) {
      return "null";
    }
    return o.toString().replace("\n", "\n    ");
  }
}

