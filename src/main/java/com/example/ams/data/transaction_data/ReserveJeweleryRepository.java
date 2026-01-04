package com.example.ams.data.transaction_data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.ZonedDateTime;
import java.util.List;

@Repository
public interface ReserveJeweleryRepository extends JpaRepository<ReserveJewelery, Long> {

    @Query(value = "SELECT r FROM ReserveJewelery r WHERE " +
            "(:sellerId is null or r.sellerId = :sellerId) AND " +
            "(:customerId is null or r.customerId = :customerId) AND " +
            "(:productId is null or r.productId = :productId) AND " +
            "(:count is null or r.count = :count) AND " +
            "(:paidAmount is null or r.paidAmount = :paidAmount) AND " +
            "(:purity is null or r.purity = :purity) AND " +
            "(:weight is null or r.weight = :weight) AND " +
            "(:pendingAmount is null or r.pendingAmount = :pendingAmount) AND " +
            "(:totalAmount is null or r.totalAmount = :totalAmount) AND " +
            "(:reservationDate is null or r.reservationDate = :reservationDate)")
    List<ReserveJewelery> findAllByCriteria(Long sellerId, Long customerId, Long productId,
                                            Double count, Double paidAmount, Integer purity, Double weight,
                                            Double pendingAmount, Double totalAmount, ZonedDateTime reservationDate);
}