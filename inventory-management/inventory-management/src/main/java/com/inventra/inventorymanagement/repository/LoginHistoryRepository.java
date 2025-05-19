package com.inventra.inventorymanagement.repository;

import com.inventra.inventorymanagement.model.LoginHistory;
import com.inventra.inventorymanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LoginHistoryRepository extends JpaRepository<LoginHistory, Integer> {
    Optional<LoginHistory> findTopByUserOrderByLoginTimeDesc(User user);
}
