package com.stommarket24.repo;

import com.stommarket24.domain.PushDevice;
import com.stommarket24.domain.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

public interface PushDeviceRepository extends JpaRepository<PushDevice, Long> {
    Optional<PushDevice> findByToken(String token);

    @Transactional
    long deleteByTokenAndUserId(String token, Long userId);

    @Query("select d from PushDevice d where d.userId in (select u.id from AppUser u join u.roles r where r = :role)")
    List<PushDevice> findByUserRole(@Param("role") Role role);
}
