package com.example.ss12_ss03.entity;

import com.example.ss12_ss03.config.AesEncryptor;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ekyc_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EkycSession {

    @Id
    private UUID id;

    @Convert(converter = AesEncryptor.class)
    @Column(name = "phone_number", length = 255)
    private String phoneNumber;

    @Convert(converter = AesEncryptor.class)
    @Column(name = "email", length = 255)
    private String email;

    @Convert(converter = AesEncryptor.class)
    @Column(name = "full_name", length = 255)
    private String fullName;

    @Column(name = "dob")
    private LocalDate dob;

    @Column(name = "gender", length = 10)
    private String gender;

    @Convert(converter = AesEncryptor.class)
    @Column(name = "hometown", length = 255)
    private String hometown;

    @Convert(converter = AesEncryptor.class)
    @Column(name = "permanent_address", length = 500)
    private String permanentAddress;

    @Convert(converter = AesEncryptor.class)
    @Column(name = "id_card_number", length = 255)
    private String idCardNumber;

    @Column(name = "id_card_issued_date")
    private LocalDate idCardIssuedDate;

    @Convert(converter = AesEncryptor.class)
    @Column(name = "id_card_issued_place", length = 255)
    private String idCardIssuedPlace;

    @Convert(converter = AesEncryptor.class)
    @Column(name = "current_address", length = 500)
    private String currentAddress;

    @Column(name = "occupation", length = 100)
    private String occupation;

    @Column(name = "id_card_front_url", length = 500)
    private String idCardFrontUrl;

    @Column(name = "id_card_back_url", length = 500)
    private String idCardBackUrl;

    @Column(name = "face_selfie_url", length = 500)
    private String faceSelfieUrl;

    @Column(name = "is_phone_verified")
    private boolean phoneVerified;

    @Column(name = "ocr_status", length = 20)
    private String ocrStatus;

    @Column(name = "liveness_status", length = 20)
    private String livenessStatus;

    @Column(name = "face_matching_score")
    private Double faceMatchingScore;

    @Column(name = "face_matching_status", length = 20)
    private String faceMatchingStatus;

    @Column(name = "face_verification_attempts")
    private int faceVerificationAttempts;

    @Column(name = "aml_status", length = 20)
    private String amlStatus;

    @Column(name = "fraud_status", length = 20)
    private String fraudStatus;

    @Column(name = "step", length = 30)
    private String step;

    @Column(name = "manual_review_notes", length = 500)
    private String manualReviewNotes;

    @Column(name = "reviewed_by", length = 100)
    private String reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (id == null) {
            id = UUID.randomUUID();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
