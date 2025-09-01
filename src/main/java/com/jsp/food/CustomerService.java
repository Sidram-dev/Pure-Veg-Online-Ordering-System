package com.jsp.food;


import com.jsp.food.entity.Customer;
import com.jsp.food.repository.CustomerRepository;

import java.security.SecureRandom;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    public Customer registerCustomer(Customer customer) {
        if (customerRepository.existsByEmail(customer.getEmail())) {
            return null; // Email already exists
        }
        return customerRepository.save(customer);
    }

    public Customer loginCustomer(String email, String password) {
        return customerRepository.findByEmailAndPassword(email, password);
    }
    

  
}

