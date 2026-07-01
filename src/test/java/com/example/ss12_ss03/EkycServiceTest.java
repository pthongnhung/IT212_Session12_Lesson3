package com.example.ss12_ss03;

import com.example.ss12_ss03.dto.*;
import com.example.ss12_ss03.entity.Customer;
import com.example.ss12_ss03.entity.EkycSession;
import com.example.ss12_ss03.exception.EkycException;
import com.example.ss12_ss03.repository.CustomerRepository;
import com.example.ss12_ss03.repository.EkycSessionRepository;
import com.example.ss12_ss03.security.JwtTokenProvider;
import com.example.ss12_ss03.service.EkycService;
import com.example.ss12_ss03.service.OtpService;
import com.example.ss12_ss03.service.mock.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EkycServiceTest {

    @InjectMocks
    private EkycService ekycService;

    @Mock
    private EkycSessionRepository sessionRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private OtpService otpService;

    @Mock
    private MockOcrService ocrService;

    @Mock
    private MockLivenessService livenessService;

    @Mock
    private MockFaceMatchingService faceMatchingService;

    @Mock
    private MockCoreBankingService coreBankingService;

    @Mock
    private MockAmlService amlService;

    @Mock
    private MockNotificationService notificationService;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRegister_Success() {
        RegisterRequest request = new RegisterRequest();
        request.setPhoneNumber("0987654321");
        request.setEmail("test@email.com");
        request.setFullName("Nguyen Van A");
        request.setDob(LocalDate.of(1995, 8, 15));
        request.setConsentNdr13(true);

        when(customerRepository.existsByPhoneNumber(anyString())).thenReturn(false);
        when(customerRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(sessionRepository.findByPhoneNumber(anyString())).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> ekycService.register(request));
        verify(otpService, times(1)).generateAndSendOtp(request.getPhoneNumber());
    }

    @Test
    void testRegister_DuplicatePhone() {
        RegisterRequest request = new RegisterRequest();
        request.setPhoneNumber("0987654321");

        when(customerRepository.existsByPhoneNumber(anyString())).thenReturn(true);

        EkycException exception = assertThrows(EkycException.class, () -> ekycService.register(request));
        assertEquals("DUPLICATE_CUSTOMER", exception.getErrorCode());
    }

    @Test
    void testVerifyOtp_Success() {
        VerifyOtpRequest request = new VerifyOtpRequest();
        request.setPhoneNumber("0987654321");
        request.setOtpCode("123456");

        when(otpService.verifyOtp(anyString(), anyString())).thenReturn(true);
        when(tokenProvider.generateSessionToken(any(UUID.class))).thenReturn("jwt-session-token");

        String token = ekycService.verifyOtpAndGenerateToken(request);
        
        assertNotNull(token);
        assertEquals("jwt-session-token", token);
        verify(sessionRepository, times(1)).save(any(EkycSession.class));
    }

    @Test
    void testUploadCccd_Success() {
        UUID sessionId = UUID.randomUUID();
        EkycSession session = EkycSession.builder()
                .id(sessionId)
                .phoneNumber("0987654321")
                .phoneVerified(true)
                .step("REGISTRATION")
                .build();

        MockMultipartFile front = new MockMultipartFile("frontImage", "front.jpg", "image/jpeg", new byte[10]);
        MockMultipartFile back = new MockMultipartFile("backImage", "back.jpg", "image/jpeg", new byte[10]);

        Map<String, Object> ocrData = Map.of(
                "idCardNumber", "034206001234",
                "fullName", "NGUYEN VAN A",
                "dob", LocalDate.of(1995, 8, 15),
                "gender", "Nam",
                "hometown", "Hanoi",
                "permanentAddress", "Hanoi",
                "idCardIssuedDate", LocalDate.of(2021, 5, 20),
                "idCardIssuedPlace", "Cuc Canh sat"
        );

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
        when(ocrService.performOcr(front, back)).thenReturn(ocrData);

        EkycSessionResponse response = ekycService.uploadCccd(sessionId, front, back);

        assertNotNull(response);
        assertEquals("034206001234", response.getIdCardNumber());
        assertEquals("NGUYEN VAN A", response.getFullName());
        assertEquals("OCR_UPLOADED", response.getStep());
        verify(sessionRepository, times(1)).save(session);
    }

    @Test
    void testConfirmOcr_Success() {
        UUID sessionId = UUID.randomUUID();
        EkycSession session = EkycSession.builder()
                .id(sessionId)
                .step("OCR_UPLOADED")
                .build();

        ConfirmOcrRequest request = new ConfirmOcrRequest();
        request.setCurrentAddress("123 Street");
        request.setOccupation("Developer");
        request.setGender("Nam");

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));

        assertDoesNotThrow(() -> ekycService.confirmOcr(sessionId, request));
        assertEquals("123 Street", session.getCurrentAddress());
        assertEquals("Developer", session.getOccupation());
        assertEquals("OCR_CONFIRMED", session.getStep());
        verify(sessionRepository, times(1)).save(session);
    }

    @Test
    void testVerifyFace_Success() {
        UUID sessionId = UUID.randomUUID();
        EkycSession session = EkycSession.builder()
                .id(sessionId)
                .step("OCR_CONFIRMED")
                .faceVerificationAttempts(0)
                .build();

        MockMultipartFile selfie = new MockMultipartFile("selfieImage", "selfie.jpg", "image/jpeg", new byte[10]);

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
        when(livenessService.checkLiveness(selfie)).thenReturn(true);
        when(faceMatchingService.matchFace(selfie)).thenReturn(90.0);

        Map<String, Object> result = ekycService.verifyFace(sessionId, selfie);

        assertEquals("SUCCESS", result.get("status"));
        assertEquals(90.0, result.get("matchingScore"));
        assertEquals("FACE_VERIFIED", session.getStep());
        assertEquals("PASS", session.getLivenessStatus());
        assertEquals("SUCCESS", session.getFaceMatchingStatus());
        verify(sessionRepository, times(1)).save(session);
    }

    @Test
    void testVerifyFace_LowMatchingScore() {
        UUID sessionId = UUID.randomUUID();
        EkycSession session = EkycSession.builder()
                .id(sessionId)
                .step("OCR_CONFIRMED")
                .faceVerificationAttempts(0)
                .build();

        MockMultipartFile selfie = new MockMultipartFile("selfieImage", "selfie.jpg", "image/jpeg", new byte[10]);

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
        when(livenessService.checkLiveness(selfie)).thenReturn(true);
        when(faceMatchingService.matchFace(selfie)).thenReturn(75.0);

        EkycException exception = assertThrows(EkycException.class, () -> ekycService.verifyFace(sessionId, selfie));
        assertEquals("FACE_UNMATCHED", exception.getErrorCode());
        assertEquals("FAILED", session.getFaceMatchingStatus());
        verify(sessionRepository, times(1)).save(session);
    }

    @Test
    void testActivateAccount_Success() {
        UUID sessionId = UUID.randomUUID();
        EkycSession session = EkycSession.builder()
                .id(sessionId)
                .phoneNumber("0987654321")
                .email("test@email.com")
                .fullName("NGUYEN VAN A")
                .idCardNumber("034206001234")
                .dob(LocalDate.of(1995, 8, 15))
                .step("FACE_VERIFIED")
                .build();

        ActivateRequest request = new ActivateRequest();
        request.setPassword("Password@123");
        request.setTransactionPin("123456");

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
        when(customerRepository.existsByPhoneNumber(anyString())).thenReturn(false);
        when(customerRepository.existsByIdCardNumber(anyString())).thenReturn(false);
        when(amlService.checkAml(anyString(), anyString())).thenReturn(true);
        when(amlService.checkFraud(anyString(), anyString())).thenReturn(true);
        when(coreBankingService.createCifAndAccount(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(Map.of("cif", "87654321", "accountNumber", "0123456789"));
        when(passwordEncoder.encode(anyString())).thenReturn("hashed-string");

        Map<String, String> result = ekycService.activateAccount(sessionId, request);

        assertEquals("87654321", result.get("cif"));
        assertEquals("0123456789", result.get("accountNumber"));
        assertEquals("COMPLETED", session.getStep());
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    void testActivateAccount_AmlFailed_TriggersPendingReview() {
        UUID sessionId = UUID.randomUUID();
        EkycSession session = EkycSession.builder()
                .id(sessionId)
                .phoneNumber("0987654321")
                .email("test@email.com")
                .fullName("NGUYEN VAN A")
                .idCardNumber("034206001234")
                .dob(LocalDate.of(1995, 8, 15))
                .step("FACE_VERIFIED")
                .build();

        ActivateRequest request = new ActivateRequest();
        request.setPassword("Password@123");
        request.setTransactionPin("123456");

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(session));
        when(customerRepository.existsByPhoneNumber(anyString())).thenReturn(false);
        when(customerRepository.existsByIdCardNumber(anyString())).thenReturn(false);
        when(amlService.checkAml(anyString(), anyString())).thenReturn(false);
        when(amlService.checkFraud(anyString(), anyString())).thenReturn(true);

        EkycException exception = assertThrows(EkycException.class, () -> ekycService.activateAccount(sessionId, request));
        assertEquals("PENDING_REVIEW", exception.getErrorCode());
        assertEquals("PENDING_REVIEW", session.getStep());
        assertEquals("FAIL", session.getAmlStatus());
        verify(customerRepository, never()).save(any(Customer.class));
    }
}
