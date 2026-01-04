package com.example.ams.data.daily_price;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DailyPriceHistoryRepository extends JpaRepository<DailyPriceHistory, Long> {

    List<DailyPriceHistory> findAllByProductItemId(Long productItemId);


    List<DailyPriceHistory> findByProductItemId(Long productItemId);
}
