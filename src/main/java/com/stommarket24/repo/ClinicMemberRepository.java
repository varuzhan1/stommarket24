package com.stommarket24.repo;

import com.stommarket24.domain.ClinicMember;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ClinicMemberRepository extends JpaRepository<ClinicMember, Long> {
    Optional<ClinicMember> findByClinicIdAndUserId(Long clinicId, Long userId);
    List<ClinicMember> findByUserIdOrderByIdAsc(Long userId);
    List<ClinicMember> findByClinicIdOrderByIdAsc(Long clinicId);
}
