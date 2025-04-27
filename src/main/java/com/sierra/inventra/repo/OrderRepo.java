package com.sierra.inventra.repo;

import com.sierra.inventra.model.Orders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepo extends JpaRepository<Orders, Integer> {


    // Custom method to find orders by status
    List<Orders> findByStatus(String status);

}