package com.stommarket24.repo;

import com.stommarket24.domain.ClinicInvitation;
import com.stommarket24.domain.InvitationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ClinicInvitationRepository extends JpaRepository<ClinicInvitation, Long> {
    Optional<ClinicInvitation> findByClinicIdAndInviteeId(Long clinicId, Long inviteeId);
    List<ClinicInvitation> findByClinicIdOrderByCreatedAtDesc(Long clinicId);
    List<ClinicInvitation> findByInviteeIdAndStatusOrderByCreatedAtDesc(Long inviteeId, InvitationStatus status);

    /** SELECT ... FOR UPDATE: accept / decline / cancel of one invitation run one at a time. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from ClinicInvitation i where i.id = :id")
    Optional<ClinicInvitation> lockById(@Param("id") Long id);
}
