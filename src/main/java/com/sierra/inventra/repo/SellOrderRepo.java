package com.sierra.inventra.repo;

import com.sierra.inventra.model.SellOrders;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public interface SellOrderRepo extends JpaRepository<SellOrders, Integer> {
    List<SellOrders> findByStatus(String status);
    SellOrders findBySoNumber(int soNumber);

    @Modifying
    @Transactional
    @Query("DELETE FROM SellOrders o WHERE o.soNumber = :soNumber AND LOWER(o.status) = 'pending'")
    int deleteIfPending(@Param("soNumber") Integer soNumber);

    List<SellOrders> findAll(Specification<SellOrders> spec, Sort orderDate);
    @Query("SELECT so FROM SellOrders so JOIN FETCH so.itemCode WHERE so.soNumber = :soNumber")
    Optional<SellOrders> findBySoNumberWithItem(@Param("soNumber") Integer soNumber);
}