package com.jsp.food.repository;

import com.jsp.food.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Find customer by email and password
    Customer findByEmailAndPassword(String email, String password);

    // Optional: check if email already exists
    boolean existsByEmail(String email);
}
