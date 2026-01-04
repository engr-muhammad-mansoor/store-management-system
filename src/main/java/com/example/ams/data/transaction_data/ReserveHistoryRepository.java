package com.example.ams.data.transaction_data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReserveHistoryRepository extends JpaRepository<ReserveHistory, Long> {
}
