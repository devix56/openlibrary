package de.hda.stdalacro.openlibrary.bookservice.entity;

import jakarta.annotation.Nonnull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanRepo extends JpaRepository<LoanBE, String> {

    @Query("SELECT l FROM LoanBE l WHERE l.userId = ?1")
    List<LoanBE> findLoansByUserId(@Nonnull final String userId);
}
