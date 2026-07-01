package com.example.ss12_ss03.entity;

import com.example.ss12_ss03.config.AesEncryptor;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cif", length = 50, unique = true, nullable = false)
    private String cif;

    @Column(name = "account_number", length = 50, unique = true, nullable = false)
    private String accountNumber;

    @Convert(converter = AesEncryptor.class)
    @Column(name = "phone_number", length = 255, unique = true, nullable = false)
    private String phoneNumber;

    @Convert(converter = AesEncryptor.class)
    @Column(name = "email", length = 255, nullable = false)
    private String email;

    @Convert(converter = AesEncryptor.class)
    @Column(name = "full_name", length = 255, nullable = false)
    private String fullName;

    @Column(name = "dob", nullable = false)
    private LocalDate dob;

    @Convert(converter = AesEncryptor.class)
    @Column(name = "id_card_number", length = 255, unique = true, nullable = false)
    private String idCardNumber;

    @Column(name = "password", length = 255, nullable = false)
    private String password;

    @Column(name = "transaction_pin", length = 255, nullable = false)
    private String transactionPin;

    @Column(name = "status", length = 20, nullable = false)
    private String status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
