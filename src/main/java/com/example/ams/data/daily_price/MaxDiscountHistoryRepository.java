package com.example.ams.data.daily_price;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MaxDiscountHistoryRepository extends JpaRepository<MaxDiscountHistory, Long> {
}
