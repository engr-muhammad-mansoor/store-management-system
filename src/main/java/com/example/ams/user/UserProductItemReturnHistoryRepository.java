package com.example.ams.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserProductItemReturnHistoryRepository extends JpaRepository<UserProductItemReturnHistory, Long> {
}