package com.example.queuemate.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.queuemate.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Customer findByEmailAndPassword(String email, String password);
     Customer findByEmail(String email); 

}
