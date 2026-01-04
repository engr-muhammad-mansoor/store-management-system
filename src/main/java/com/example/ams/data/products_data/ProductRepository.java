package com.example.ams.data.products_data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsByDescription(String description);

    boolean existsByDescriptionAndIdNot(String description, Long productId);



    Optional<Product> findById(Long productId);

    boolean existsByMaterial(String material);

    List<Product> findAllByDescription(String productDescription);

    List<Product> findAllByMaterial(String productMaterial);

    boolean existsByBrandAndMaterialAndTypeAndDescriptionAndCategoryAndModel(String brand, String material, String type, String description, String category, String model);

    @Query("SELECT p FROM Product p " +
            "WHERE (:brand IS NULL OR p.brand = :brand) " +
            "AND (:model IS NULL OR p.model = :model) " +
            "AND (:category IS NULL OR p.category = :category) " +
            "AND (:type IS NULL OR p.type = :type) " +
            "AND (:description IS NULL OR p.description = :description) " +
            "AND (:material IS NULL OR p.material = :material)")
    List<Product> findAllByOptionalCriteria(String brand, String model, String category, String type, String description, String material);


//    @Modifying
//    @Query("UPDATE Product p SET p.dailyPrice = :newPrice WHERE p.id = :productId")
//    void updateDailyPriceByProductId(@Param("productId") Long productId, @Param("newPrice") double newPrice);
}
