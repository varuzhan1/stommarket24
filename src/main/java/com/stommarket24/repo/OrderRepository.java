package com.stommarket24.repo;

import com.stommarket24.domain.CustomerOrder;
import com.stommarket24.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {
    Optional<CustomerOrder> findByNumber(String number);
    List<CustomerOrder> findAllByOrderByIdDesc();
    List<CustomerOrder> findByStatusOrderByIdDesc(OrderStatus status);
    long countByStatus(OrderStatus status);
    @Query("select coalesce(sum(o.total), 0) from CustomerOrder o where o.status = com.stommarket24.domain.OrderStatus.DELIVERED")
    long deliveredRevenue();
}
