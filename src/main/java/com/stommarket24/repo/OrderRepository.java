package com.stommarket24.repo;

import com.stommarket24.domain.CustomerOrder;
import com.stommarket24.domain.OrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {
    Optional<CustomerOrder> findByNumber(String number);
    List<CustomerOrder> findAllByOrderByIdDesc();
    List<CustomerOrder> findByStatusOrderByIdDesc(OrderStatus status);
    long countByStatus(OrderStatus status);
    List<CustomerOrder> findByUserIdOrderByIdDesc(Long userId);

    /** Locks the order row so two status changes (e.g. double "cancel") can't both return stock. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from CustomerOrder o where o.id = :id")
    Optional<CustomerOrder> lockById(@Param("id") Long id);
    List<CustomerOrder> findByClinicIdOrderByIdDesc(Long clinicId);
    @Query("select coalesce(sum(o.total), 0) from CustomerOrder o where o.status = com.stommarket24.domain.OrderStatus.DELIVERED")
    long deliveredRevenue();
}
