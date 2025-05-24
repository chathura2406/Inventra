package com.sierra.inventra.repo;


import com.sierra.inventra.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepo extends JpaRepository<User, Integer> {


    // Spring Data JPA will automatically generate the query
    User findByUsername(String username);
}
