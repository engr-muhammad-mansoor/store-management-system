package com.example.ams.data.transaction_data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseHistoryRepository extends JpaRepository<PurchaseHistory, Long> {
    List<PurchaseHistory> findByCustomerIdOrderByTransactionDateAndTimeDesc(Long buyerId);

    PurchaseHistory findByReservationId(Long reservationId);

    List<PurchaseHistory> findByCustomerIdAndTransactionTypeIgnoreCaseOrderByTransactionDateAndTimeDesc(Long buyerId, String addedToCart);
}
