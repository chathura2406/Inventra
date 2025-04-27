package com.sierra.inventra.repo;

import sierra.inventra.crud.model.Orders;
import com.sierra.inventra.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepo extends JpaRepository<Orders, Integer> {

//    Orders findByStatus(String status);

    // Custom method to find orders by status
    List<Orders> findByStatus(String status);

}