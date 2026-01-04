package com.example.ams.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface UserProductItemLinkRepository extends JpaRepository<UserProductItemLink, Long> {

    @Query("SELECT upil.count FROM UserProductItemLink upil WHERE upil.userId = :userId AND upil.productId = :productId AND upil.purity = :purity")
    Optional<Long> findCountByUserIdAndProductIdAndPurity(@Param("userId") Long userId, @Param("productId") Long productId, @Param("purity") int purity);
    UserProductItemLink findByUserIdAndProductIdAndPurity(Long id, Long id1, int purity);

    boolean existsByUserIdAndProductIdAndPurity(Long id, Long id1, int purity);
}
