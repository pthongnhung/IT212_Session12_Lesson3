package com.example.ss12_ss03.repository;

import com.example.ss12_ss03.entity.EkycSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EkycSessionRepository extends JpaRepository<EkycSession, UUID> {
    Optional<EkycSession> findByPhoneNumber(String phoneNumber);
    Optional<EkycSession> findByIdCardNumber(String idCardNumber);
    List<EkycSession> findByStep(String step);
}
