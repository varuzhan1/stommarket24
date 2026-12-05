package com.stommarket24.repo;

import com.stommarket24.domain.ClinicInvite;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ClinicInviteRepository extends JpaRepository<ClinicInvite, Long> {
    /** Locks the invite so that a single-use link can't be accepted twice at the same time. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from ClinicInvite i where i.token = :token")
    Optional<ClinicInvite> lockByToken(@Param("token") String token);

    List<ClinicInvite> findByClinicIdAndUsedByIsNullOrderByIdDesc(Long clinicId);
}
