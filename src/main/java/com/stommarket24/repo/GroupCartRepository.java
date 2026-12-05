package com.stommarket24.repo;

import com.stommarket24.domain.GroupCart;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface GroupCartRepository extends JpaRepository<GroupCart, Long> {
    Optional<GroupCart> findByClinicId(Long clinicId);

    /** SELECT ... FOR UPDATE: every add / change / checkout of one clinic's cart runs one at a time. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from GroupCart c where c.clinic.id = :clinicId")
    Optional<GroupCart> lockByClinicId(@Param("clinicId") Long clinicId);
}
