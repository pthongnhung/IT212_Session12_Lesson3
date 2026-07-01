package com.example.ss12_ss03.service;

import com.example.ss12_ss03.dto.AdminLoginRequest;
import com.example.ss12_ss03.dto.EkycSessionResponse;
import com.example.ss12_ss03.entity.AdminUser;
import com.example.ss12_ss03.entity.AuditLog;
import com.example.ss12_ss03.entity.Customer;
import com.example.ss12_ss03.entity.EkycSession;
import com.example.ss12_ss03.exception.EkycException;
import com.example.ss12_ss03.repository.AdminUserRepository;
import com.example.ss12_ss03.repository.AuditLogRepository;
import com.example.ss12_ss03.repository.CustomerRepository;
import com.example.ss12_ss03.repository.EkycSessionRepository;
import com.example.ss12_ss03.security.JwtTokenProvider;
import com.example.ss12_ss03.service.mock.MockCoreBankingService;
import com.example.ss12_ss03.service.mock.MockNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AdminService {

    @Autowired
    private AdminUserRepository adminUserRepository;

    @Autowired
    private EkycSessionRepository sessionRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private MockCoreBankingService coreBankingService;

    @Autowired
    private MockNotificationService notificationService;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public String login(AdminLoginRequest request) {
        AdminUser admin = adminUserRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new EkycException("INVALID_CREDENTIALS", "Tên đăng nhập hoặc mật khẩu không đúng"));

        if (!passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            throw new EkycException("INVALID_CREDENTIALS", "Tên đăng nhập hoặc mật khẩu không đúng");
        }

        return tokenProvider.generateAdminToken(admin.getUsername(), admin.getRole());
    }

    public List<EkycSessionResponse> getPendingSessions() {
        return sessionRepository.findByStep("PENDING_REVIEW").stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public EkycSessionResponse getSessionDetail(UUID sessionId, String operatorUsername, String ipAddress) {
        AdminUser operator = getOperator(operatorUsername);
        EkycSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new EkycException("SESSION_NOT_FOUND", "Hồ sơ eKYC không tồn tại"));

        // Ghi log kiểm toán bắt buộc khi xem thông tin cá nhân (NFR-01)
        AuditLog log = AuditLog.builder()
                .operator(operator.getUsername())
                .role(operator.getRole())
                .action("VIEW_SESSION_DETAILS")
                .targetSessionId(sessionId.toString())
                .details("Xem chi tiết hồ sơ định danh eKYC SĐT: " + session.getPhoneNumber() + ", Họ tên: " + session.getFullName())
                .ipAddress(ipAddress)
                .timestamp(LocalDateTime.now())
                .build();
        auditLogRepository.save(log);

        return mapToResponse(session);
    }

    @Transactional
    public void approveSession(UUID sessionId, String operatorUsername, String reviewNotes, String ipAddress) {
        AdminUser operator = getOperator(operatorUsername);
        
        if (!"ADMIN".equals(operator.getRole())) {
            throw new EkycException("FORBIDDEN_ACTION", "Chỉ có vai trò ADMIN mới được phê duyệt hồ sơ");
        }

        EkycSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new EkycException("SESSION_NOT_FOUND", "Hồ sơ eKYC không tồn tại"));

        if (!"PENDING_REVIEW".equals(session.getStep())) {
            throw new EkycException("INVALID_STEP", "Hồ sơ không ở trạng thái chờ duyệt (Pending Review)");
        }

        // Tạo CIF và số tài khoản từ Core Banking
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
                    // Phê duyệt thủ công thì mật khẩu mặc định sẽ là SĐT và bắt buộc đổi mật khẩu sau khi Onboarding
                    .password(passwordEncoder.encode("Abc@12345")) 
                    .transactionPin(passwordEncoder.encode("123456"))
                    .status("ACTIVE")
                    .build();

            customerRepository.save(customer);

            // Cập nhật trạng thái session
            session.setStep("COMPLETED");
            session.setReviewedBy(operator.getUsername());
            session.setReviewedAt(LocalDateTime.now());
            session.setManualReviewNotes(reviewNotes);
            sessionRepository.save(session);

            // Ghi audit log
            AuditLog log = AuditLog.builder()
                    .operator(operator.getUsername())
                    .role(operator.getRole())
                    .action("APPROVE_SESSION")
                    .targetSessionId(sessionId.toString())
                    .details("Phê duyệt thủ công hồ sơ eKYC. Cấp CIF: " + cif + ", STK: " + accountNumber + ". Ghi chú: " + reviewNotes)
                    .ipAddress(ipAddress)
                    .timestamp(LocalDateTime.now())
                    .build();
            auditLogRepository.save(log);

            // Gửi thông báo
            notificationService.sendWelcomeMessage(session.getEmail(), session.getFullName(), accountNumber);

        } catch (Exception e) {
            throw new EkycException("CORE_ERROR", "Phê duyệt thất bại do lỗi Core Banking: " + e.getMessage());
        }
    }

    @Transactional
    public void rejectSession(UUID sessionId, String operatorUsername, String reviewNotes, String ipAddress) {
        AdminUser operator = getOperator(operatorUsername);

        if (!"ADMIN".equals(operator.getRole())) {
            throw new EkycException("FORBIDDEN_ACTION", "Chỉ có vai trò ADMIN mới được từ chối hồ sơ");
        }

        EkycSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new EkycException("SESSION_NOT_FOUND", "Hồ sơ eKYC không tồn tại"));

        if (!"PENDING_REVIEW".equals(session.getStep())) {
            throw new EkycException("INVALID_STEP", "Hồ sơ không ở trạng thái chờ duyệt (Pending Review)");
        }

        session.setStep("REJECTED");
        session.setReviewedBy(operator.getUsername());
        session.setReviewedAt(LocalDateTime.now());
        session.setManualReviewNotes(reviewNotes);
        sessionRepository.save(session);

        // Ghi audit log
        AuditLog log = AuditLog.builder()
                .operator(operator.getUsername())
                .role(operator.getRole())
                .action("REJECT_SESSION")
                .targetSessionId(sessionId.toString())
                .details("Từ chối thủ công hồ sơ eKYC. Lý do từ chối: " + reviewNotes)
                .ipAddress(ipAddress)
                .timestamp(LocalDateTime.now())
                .build();
        auditLogRepository.save(log);
    }

    public List<AuditLog> getAuditLogs(String operatorUsername, String ipAddress) {
        AdminUser operator = getOperator(operatorUsername);
        
        // Ghi log việc truy cập xem logs
        AuditLog log = AuditLog.builder()
                .operator(operator.getUsername())
                .role(operator.getRole())
                .action("VIEW_AUDIT_LOGS")
                .details("Truy cập xem nhật ký kiểm toán hệ thống (Audit Logs)")
                .ipAddress(ipAddress)
                .timestamp(LocalDateTime.now())
                .build();
        auditLogRepository.save(log);

        return auditLogRepository.findAllByOrderByTimestampDesc();
    }

    private AdminUser getOperator(String username) {
        return adminUserRepository.findByUsername(username)
                .orElseThrow(() -> new EkycException("OPERATOR_NOT_FOUND", "Tài khoản quản trị không tồn tại"));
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
