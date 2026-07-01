package com.example.ss12_ss03.service;

import com.example.ss12_ss03.dto.*;
import com.example.ss12_ss03.entity.Customer;
import com.example.ss12_ss03.entity.EkycSession;
import com.example.ss12_ss03.exception.EkycException;
import com.example.ss12_ss03.repository.CustomerRepository;
import com.example.ss12_ss03.repository.EkycSessionRepository;
import com.example.ss12_ss03.security.JwtTokenProvider;
import com.example.ss12_ss03.service.mock.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
public class EkycService {

    @Autowired
    private EkycSessionRepository sessionRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private OtpService otpService;

    @Autowired
    private MockOcrService ocrService;

    @Autowired
    private MockLivenessService livenessService;

    @Autowired
    private MockFaceMatchingService faceMatchingService;

    @Autowired
    private MockCoreBankingService coreBankingService;

    @Autowired
    private MockAmlService amlService;

    @Autowired
    private MockNotificationService notificationService;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public void register(RegisterRequest request) {
        // Kiểm tra xem SĐT hoặc Email đã tồn tại trong danh sách khách hàng chính thức chưa
        if (customerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new EkycException("DUPLICATE_CUSTOMER", "Số điện thoại đã được đăng ký tài khoản thanh toán tại ngân hàng");
        }
        
        Optional<Customer> existingByEmail = customerRepository.findByEmail(request.getEmail());
        if (existingByEmail.isPresent()) {
            throw new EkycException("DUPLICATE_CUSTOMER", "Email đã được đăng ký tài khoản thanh toán tại ngân hàng");
        }

        // Xóa các phiên cũ chưa hoàn tất của số điện thoại này để làm sạch
        Optional<EkycSession> oldSession = sessionRepository.findByPhoneNumber(request.getPhoneNumber());
        oldSession.ifPresent(session -> {
            if (!"COMPLETED".equals(session.getStep())) {
                sessionRepository.delete(session);
            }
        });

        // Gửi OTP
        otpService.generateAndSendOtp(request.getPhoneNumber());
    }

    @Transactional
    public String verifyOtpAndGenerateToken(VerifyOtpRequest request) {
        // Xác thực OTP
        otpService.verifyOtp(request.getPhoneNumber(), request.getOtpCode());

        // Tạo eKYC Session lưu thông tin nháp
        UUID sessionId = UUID.randomUUID();
        EkycSession session = EkycSession.builder()
                .id(sessionId)
                .phoneNumber(request.getPhoneNumber())
                .phoneVerified(true)
                .step("REGISTRATION")
                .ocrStatus("PENDING")
                .livenessStatus("PENDING")
                .faceMatchingStatus("PENDING")
                .faceVerificationAttempts(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        sessionRepository.save(session);

        // Sinh và trả về JWT Session Token
        return tokenProvider.generateSessionToken(sessionId);
    }

    @Transactional
    public EkycSessionResponse uploadCccd(UUID sessionId, MultipartFile frontImage, MultipartFile backImage) {
        EkycSession session = getSession(sessionId);

        if (!session.isPhoneVerified()) {
            throw new EkycException("PHONE_NOT_VERIFIED", "Số điện thoại chưa được xác thực OTP");
        }

        try {
            // Gọi OCR dịch vụ
            Map<String, Object> ocrData = ocrService.performOcr(frontImage, backImage);

            session.setIdCardNumber((String) ocrData.get("idCardNumber"));
            session.setFullName((String) ocrData.get("fullName"));
            session.setDob((LocalDate) ocrData.get("dob"));
            session.setGender((String) ocrData.get("gender"));
            session.setHometown((String) ocrData.get("hometown"));
            session.setPermanentAddress((String) ocrData.get("permanentAddress"));
            session.setIdCardIssuedDate((LocalDate) ocrData.get("idCardIssuedDate"));
            session.setIdCardIssuedPlace((String) ocrData.get("idCardIssuedPlace"));
            
            session.setIdCardFrontUrl("/uploads/front_" + sessionId + ".jpg");
            session.setIdCardBackUrl("/uploads/back_" + sessionId + ".jpg");
            session.setOcrStatus("SUCCESS");
            session.setStep("OCR_UPLOADED");
            
            sessionRepository.save(session);

            return mapToResponse(session);
        } catch (IllegalArgumentException e) {
            session.setOcrStatus("FAILED");
            sessionRepository.save(session);
            throw new EkycException("OCR_QUALITY_ERROR", e.getMessage());
        } catch (Exception e) {
            session.setOcrStatus("FAILED");
            sessionRepository.save(session);
            throw new EkycException("OCR_PROCESS_ERROR", "Không thể xử lý đọc CCCD: " + e.getMessage());
        }
    }

    @Transactional
    public void confirmOcr(UUID sessionId, ConfirmOcrRequest request) {
        EkycSession session = getSession(sessionId);

        if (!"OCR_UPLOADED".equals(session.getStep())) {
            throw new EkycException("INVALID_STEP", "Vui lòng hoàn thành bước tải ảnh CCCD trước");
        }

        // Cập nhật các trường phụ, cấm sửa họ tên, số CCCD, DOB (NFR-04)
        session.setCurrentAddress(request.getCurrentAddress());
        session.setOccupation(request.getOccupation());
        if (request.getGender() != null && !request.getGender().isEmpty()) {
            session.setGender(request.getGender());
        }
        
        session.setStep("OCR_CONFIRMED");
        sessionRepository.save(session);
    }

    @Transactional
    public Map<String, Object> verifyFace(UUID sessionId, MultipartFile selfieImage) {
        EkycSession session = getSession(sessionId);

        if (!"OCR_CONFIRMED".equals(session.getStep())) {
            throw new EkycException("INVALID_STEP", "Vui lòng xác nhận thông tin CCCD trước");
        }

        // Giới hạn 3 lần thử quét sinh trắc học (FR-FAC-04)
        if (session.getFaceVerificationAttempts() >= 3) {
            session.setStep("REJECTED");
            sessionRepository.save(session);
            throw new EkycException("FACE_LIMIT_EXCEEDED", "Bạn đã vượt quá số lần quét khuôn mặt cho phép (3 lần). Luồng eKYC bị khóa trong 24 giờ");
        }

        session.setFaceVerificationAttempts(session.getFaceVerificationAttempts() + 1);

        // 1. Kiểm tra Liveness
        boolean livenessPass = livenessService.checkLiveness(selfieImage);
        if (!livenessPass) {
            session.setLivenessStatus("FAIL");
            sessionRepository.save(session);
            throw new EkycException("LIVENESS_FAILED", "Kiểm tra người thật thất bại (Liveness Fail). Vui lòng thử lại");
        }
        session.setLivenessStatus("PASS");

        // 2. So khớp khuôn mặt (Face Matching)
        double score = faceMatchingService.matchFace(selfieImage);
        session.setFaceMatchingScore(score);
        session.setFaceSelfieUrl("/uploads/selfie_" + sessionId + ".jpg");

        if (score < 85.0) { // Ngưỡng an toàn mặc định là >= 85%
            session.setFaceMatchingStatus("FAILED");
            sessionRepository.save(session);
            throw new EkycException("FACE_UNMATCHED", String.format("Khuôn mặt không trùng khớp với ảnh chân dung CCCD (Tỷ lệ khớp: %.2f%% < 85%%)", score));
        }

        session.setFaceMatchingStatus("SUCCESS");
        session.setStep("FACE_VERIFIED");
        sessionRepository.save(session);

        return Map.of("matchingScore", score, "status", "SUCCESS", "message", "Xác thực khuôn mặt thành công");
    }

    @Transactional
    public Map<String, String> activateAccount(UUID sessionId, ActivateRequest request) {
        EkycSession session = getSession(sessionId);

        if (!"FACE_VERIFIED".equals(session.getStep())) {
            throw new EkycException("INVALID_STEP", "Vui lòng hoàn thành bước xác thực khuôn mặt trước");
        }

        // FR-ACT-01: Kiểm tra trùng lặp thông tin CCCD, SĐT một lần nữa trên hệ thống thực tế
        if (customerRepository.existsByPhoneNumber(session.getPhoneNumber())) {
            throw new EkycException("DUPLICATE_CUSTOMER", "Số điện thoại đã có CIF đăng ký trên hệ thống Core Banking");
        }
        if (customerRepository.existsByIdCardNumber(session.getIdCardNumber())) {
            throw new EkycException("DUPLICATE_CUSTOMER", "Số CCCD đã có CIF đăng ký trên hệ thống Core Banking");
        }

        // FR-ACT-02: Kiểm tra danh sách đen AML và Gian lận
        boolean amlPass = amlService.checkAml(session.getFullName(), session.getIdCardNumber());
        boolean fraudPass = amlService.checkFraud(session.getPhoneNumber(), session.getIdCardNumber());

        session.setAmlStatus(amlPass ? "PASS" : "FAIL");
        session.setFraudStatus(fraudPass ? "PASS" : "FAIL");

        // Nếu không đạt AML hoặc Fraud -> Chuyển trạng thái sang Pending Review để hậu kiểm (luồng ngoại lệ rủi ro)
        if (!amlPass || !fraudPass) {
            session.setStep("PENDING_REVIEW");
            session.setManualReviewNotes("Cảnh báo AML hoặc dấu hiệu rủi ro cao từ hệ thống phòng chống gian lận");
            sessionRepository.save(session);
            throw new EkycException("PENDING_REVIEW", "Hồ sơ của bạn được chuyển qua luồng hậu kiểm của chuyên viên ngân hàng do cảnh báo rủi ro hệ thống");
        }

        // FR-ACT-03 & FR-ACT-04: Auto Approve & Cấp CIF, Số tài khoản
        try {
            Map<String, String> coreResult = coreBankingService.createCifAndAccount(
                    session.getFullName(),
                    session.getIdCardNumber(),
                    session.getPhoneNumber(),
                    session.getEmail()
            );

            String cif = coreResult.get("cif");
            String accountNumber = coreResult.get("accountNumber");

            // Kích hoạt khách hàng chính thức
            Customer customer = Customer.builder()
                    .cif(cif)
                    .accountNumber(accountNumber)
                    .phoneNumber(session.getPhoneNumber())
                    .email(session.getEmail())
                    .fullName(session.getFullName())
                    .dob(session.getDob())
                    .idCardNumber(session.getIdCardNumber())
                    .password(passwordEncoder.encode(request.getPassword())) // Băm mật khẩu bằng BCrypt
                    .transactionPin(passwordEncoder.encode(request.getTransactionPin())) // Băm mã PIN Smart OTP
                    .status("ACTIVE")
                    .build();

            customerRepository.save(customer);

            session.setStep("COMPLETED");
            sessionRepository.save(session);

            // FR-ACT-05: Gửi SMS/Email chúc mừng
            notificationService.sendWelcomeMessage(session.getEmail(), session.getFullName(), accountNumber);

            return Map.of(
                    "cif", cif,
                    "accountNumber", accountNumber,
                    "fullName", session.getFullName(),
                    "message", "Mở tài khoản trực tuyến eKYC thành công!"
            );

        } catch (Exception e) {
            log.error("Lỗi kết nối Core Banking trong bước kích hoạt eKYC", e);
            // Luồng ngoại lệ: gặp lỗi kết nối kỹ thuật Core Banking -> Đẩy hồ sơ lên hàng đợi hậu kiểm PENDING_REVIEW
            session.setStep("PENDING_REVIEW");
            session.setManualReviewNotes("Lỗi kết nối hệ thống Core Banking khi khởi tạo tài khoản: " + e.getMessage());
            sessionRepository.save(session);
            throw new EkycException("PENDING_REVIEW", "Hệ thống Core Banking tạm thời gián đoạn. Hồ sơ của bạn đã được lưu và gửi duyệt thủ công. Vui lòng không thực hiện lại");
        }
    }

    public EkycSession getSession(UUID sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new EkycException("SESSION_NOT_FOUND", "Phiên giao dịch eKYC không tồn tại hoặc đã hết hạn"));
    }

    private EkycSessionResponse mapToResponse(EkycSession session) {
        return EkycSessionResponse.builder()
                .id(session.getId())
                .phoneNumber(session.getPhoneNumber())
                .email(session.getEmail())
                .fullName(session.getFullName())
                .dob(session.getDob())
                .gender(session.getGender())
                .hometown(session.getHometown())
                .permanentAddress(session.getPermanentAddress())
                .idCardNumber(session.getIdCardNumber())
                .idCardIssuedDate(session.getIdCardIssuedDate())
                .idCardIssuedPlace(session.getIdCardIssuedPlace())
                .currentAddress(session.getCurrentAddress())
                .occupation(session.getOccupation())
                .idCardFrontUrl(session.getIdCardFrontUrl())
                .idCardBackUrl(session.getIdCardBackUrl())
                .faceSelfieUrl(session.getFaceSelfieUrl())
                .phoneVerified(session.isPhoneVerified())
                .ocrStatus(session.getOcrStatus())
                .livenessStatus(session.getLivenessStatus())
                .faceMatchingScore(session.getFaceMatchingScore())
                .faceMatchingStatus(session.getFaceMatchingStatus())
                .amlStatus(session.getAmlStatus())
                .fraudStatus(session.getFraudStatus())
                .step(session.getStep())
                .build();
    }
}
