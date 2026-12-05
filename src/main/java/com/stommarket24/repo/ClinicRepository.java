package com.stommarket24.repo;

import com.stommarket24.domain.Clinic;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface ClinicRepository extends JpaRepository<Clinic, Long> {
    /** Serialises invitations of one clinic (no duplicate rows from a double click). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Clinic c where c.id = :id")
    Optional<Clinic> lockById(@Param("id") Long id);
}
