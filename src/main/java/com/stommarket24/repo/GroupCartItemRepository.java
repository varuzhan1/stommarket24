package com.stommarket24.repo;

import com.stommarket24.domain.GroupCartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface GroupCartItemRepository extends JpaRepository<GroupCartItem, Long> {
    List<GroupCartItem> findByCartIdOrderByIdAsc(Long cartId);
    Optional<GroupCartItem> findByCartIdAndProductIdAndAddedById(Long cartId, Long productId, Long userId);
}
