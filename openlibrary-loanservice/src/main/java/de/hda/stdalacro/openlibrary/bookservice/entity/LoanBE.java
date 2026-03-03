package de.hda.stdalacro.openlibrary.bookservice.entity;

import de.hda.stdalacro.openlibrary.common.entity.BaseEntityBE;
import de.hda.stdalacro.openlibrary.generated.model.LoanStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "loans")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class LoanBE extends BaseEntityBE {

    @NotNull
    @Column(name = "user_id", updatable = false)
    private String userId;

    @NotNull
    @Column(name = "book_id", updatable = false)
    private String bookId;

    @NotNull
    @Column(name = "loan_date", updatable = false)
    private LocalDateTime loanDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private LoanStatus status;
}
