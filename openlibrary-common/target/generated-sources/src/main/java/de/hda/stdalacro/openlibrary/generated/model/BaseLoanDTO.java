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
 * BaseLoanDTO
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-02-23T18:07:34.911225+01:00[Europe/Berlin]", comments = "Generator version: 7.17.0")
public class BaseLoanDTO {

  private String userId;

  private String bookId;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
  private @Nullable OffsetDateTime loanDate;

  private LoanStatus status;

  public BaseLoanDTO() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public BaseLoanDTO(String userId, String bookId, LoanStatus status) {
    this.userId = userId;
    this.bookId = bookId;
    this.status = status;
  }

  public BaseLoanDTO userId(String userId) {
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

  public BaseLoanDTO bookId(String bookId) {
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

  public BaseLoanDTO loanDate(@Nullable OffsetDateTime loanDate) {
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

  public BaseLoanDTO status(LoanStatus status) {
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

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    BaseLoanDTO baseLoanDTO = (BaseLoanDTO) o;
    return Objects.equals(this.userId, baseLoanDTO.userId) &&
        Objects.equals(this.bookId, baseLoanDTO.bookId) &&
        Objects.equals(this.loanDate, baseLoanDTO.loanDate) &&
        Objects.equals(this.status, baseLoanDTO.status);
  }

  @Override
  public int hashCode() {
    return Objects.hash(userId, bookId, loanDate, status);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class BaseLoanDTO {\n");
    sb.append("    userId: ").append(toIndentedString(userId)).append("\n");
    sb.append("    bookId: ").append(toIndentedString(bookId)).append("\n");
    sb.append("    loanDate: ").append(toIndentedString(loanDate)).append("\n");
    sb.append("    status: ").append(toIndentedString(status)).append("\n");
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

