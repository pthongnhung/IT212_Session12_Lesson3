package com.example.ss12_ss03.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EkycSessionResponse {
    private UUID id;
    private String phoneNumber;
    private String email;
    private String fullName;
    private LocalDate dob;
    private String gender;
    private String hometown;
    private String permanentAddress;
    private String idCardNumber;
    private LocalDate idCardIssuedDate;
    private String idCardIssuedPlace;
    private String currentAddress;
    private String occupation;
    private String idCardFrontUrl;
    private String idCardBackUrl;
    private String faceSelfieUrl;
    private boolean phoneVerified;
    private String ocrStatus;
    private String livenessStatus;
    private Double faceMatchingScore;
    private String faceMatchingStatus;
    private String amlStatus;
    private String fraudStatus;
    private String step;
}
