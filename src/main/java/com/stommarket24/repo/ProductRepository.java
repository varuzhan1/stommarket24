package com.stommarket24.repo;

import com.stommarket24.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySlug(String slug);
    boolean existsBySlug(String slug);
    List<Product> findByActiveTrue();
    List<Product> findAllByOrderByIdDesc();
    long countByPriceIsNull();
    long countByImageIsNull();
}
