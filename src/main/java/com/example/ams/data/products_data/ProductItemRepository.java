package com.example.ams.data.products_data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductItemRepository extends JpaRepository<ProductItem, Long> {
    List<ProductItem> findAllByProductIdAndPurity(Long productId, int purity);
    List<ProductItem> findAllByProductIdAndWeight(Long productId, double weight);

    @Modifying
    @Query("UPDATE ProductItem p SET p.dailyPrice = :newPrice WHERE p.id = :productItemId")
    void updateDailyPriceByProductItemId(@Param("productItemId") Long productItemId, @Param("newPrice") double newPrice);

    List<ProductItem> findAllByPurity(int purity);

    List<ProductItem> findAllByPurityAndProductId(int purity, long productId);

    boolean existsByProductIdAndPurity(long productId, int purity);

    boolean existsByIdAndProductId(Long id, Long id1);
}
