package com.example.ss12_ss03.repository;

import com.example.ss12_ss03.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByPhoneNumber(String phoneNumber);
    Optional<Customer> findByIdCardNumber(String idCardNumber);
    Optional<Customer> findByEmail(String email);
    Optional<Customer> findByCif(String cif);
    Optional<Customer> findByAccountNumber(String accountNumber);
    boolean existsByPhoneNumber(String phoneNumber);
    boolean existsByIdCardNumber(String idCardNumber);
}
