package com.stommarket24.repo;

import com.stommarket24.domain.CallbackRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CallbackRequestRepository extends JpaRepository<CallbackRequest, Long> {
    List<CallbackRequest> findAllByOrderByIdDesc();
}
