package com.example.ams.data.sales_data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalesHistoryRepository extends JpaRepository<SalesHistory, Long> {

    List<SalesHistory> findAllByProductId(long productId);

    @Query("SELECT sh FROM SalesHistory sh WHERE :itemCode = sh.soldItemCodes")
    List<SalesHistory> findByItemCode(@Param("itemCode") long itemCode);

    List<SalesHistory> findAllBySellerId(Long userId);
}
