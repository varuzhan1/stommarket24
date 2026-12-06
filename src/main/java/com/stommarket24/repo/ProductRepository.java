package com.stommarket24.repo;

import com.stommarket24.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySlug(String slug);
    boolean existsBySlug(String slug);
    List<Product> findByActiveTrue();
    List<Product> findAllByOrderByIdDesc();
    long countByPriceIsNull();
    long countByImageIsNull();
    long countByPendingImageIsNotNull();

    /**
     * Atomically takes {@code qty} units if (and only if) that many are on hand.
     * The row lock taken by UPDATE serialises concurrent buyers in the database itself, so this
     * holds across threads, JVMs and app instances: the second buyer re-checks the condition
     * against the committed row and gets 0 rows. Returns 1 on success, 0 if there is not enough stock.
     */
    @Modifying(flushAutomatically = true)
    @Query("update Product p set p.stockQty = p.stockQty - :qty where p.id = :id and p.stockQty >= :qty")
    int reserve(@Param("id") Long id, @Param("qty") int qty);

    /** Returns units to stock (order cancelled). No-op for products whose stock is not tracked. */
    @Modifying(flushAutomatically = true)
    @Query("update Product p set p.stockQty = p.stockQty + :qty where p.id = :id and p.stockQty is not null")
    int release(@Param("id") Long id, @Param("qty") int qty);

    @Query("select p.stockQty from Product p where p.id = :id")
    Integer currentStock(@Param("id") Long id);
}
