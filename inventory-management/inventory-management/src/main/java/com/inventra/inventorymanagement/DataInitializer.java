package com.inventra.inventorymanagement;

import com.inventra.inventorymanagement.model.Product;
import com.inventra.inventorymanagement.model.Role;
import com.inventra.inventorymanagement.model.User;
import com.inventra.inventorymanagement.repository.ProductRepository;
import com.inventra.inventorymanagement.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;


@Configuration
public class DataInitializer {
    @Bean
    public CommandLineRunner initAdmin(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepository.existsByUsername("admin")) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setEmail("admin@inventra.com");
                admin.setHash_password(passwordEncoder.encode("admin123"));
                admin.setRole(Role.COO);
                admin.setFirstName("System");
                admin.setLastName("Admin");
                admin.setPhoneNumber("0762725353");
                admin.setAddress("Head Office");

                userRepository.save(admin);
                System.out.println("✅ Admin user created.");
            } else {
                System.out.println("ℹ️ Admin user already exists.");
            }
        };
    }
    @Autowired
    private ProductRepository productRepository;

    @PostConstruct
    public void initProduct() {
        if (productRepository.count() == 0) {
            productRepository.saveAll(List.of(
                    Product.builder().name("Forklift").category("Warehouse").quantity(2).price(30000).build(),
                    Product.builder().name("Pallet Jack").category("Handling").quantity(5).price(500).build()
            ));
        }
    }

}
