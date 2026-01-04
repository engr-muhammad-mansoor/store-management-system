package com.example.ams.data.products_data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductItemHistoryRepository extends JpaRepository<ProductItemHistory, Long> {
    List<ProductItemHistory> findByProductItemId(Long productItemId);
}
