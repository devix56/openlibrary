package de.hda.stdalacro.openlibrary.bookservice.entity;

import de.hda.stdalacro.openlibrary.common.entity.BaseEntityBE;
import de.hda.stdalacro.openlibrary.generated.model.BookStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(name = "books")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class BookBE extends BaseEntityBE {

    @NotNull
    @Column(name = "title")
    private String title;

    @NotNull
    @Column(name = "author", updatable = false)
    private String author;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private BookStatus status;
}
