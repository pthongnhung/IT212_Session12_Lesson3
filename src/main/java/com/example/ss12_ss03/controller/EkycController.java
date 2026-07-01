package com.example.ss12_ss03.controller;

import com.example.ss12_ss03.dto.*;
import com.example.ss12_ss03.service.EkycService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ekyc")
public class EkycController {

    @Autowired
    private EkycService ekycService;

    @PostMapping("/register")
    public ResponseEntity<GenericResponse<Object>> register(@RequestBody @Valid RegisterRequest request) {
        ekycService.register(request);
        return ResponseEntity.ok(GenericResponse.success("Mã xác thực OTP đã được gửi đến số điện thoại đăng ký"));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<GenericResponse<Map<String, String>>> verifyOtp(@RequestBody @Valid VerifyOtpRequest request) {
        String token = ekycService.verifyOtpAndGenerateToken(request);
        return ResponseEntity.ok(GenericResponse.success(
                Map.of("sessionToken", token), 
                "Xác thực OTP thành công. Phiên giao dịch có hiệu lực trong 5 phút"
        ));
    }

    @PostMapping("/upload-cccd")
    public ResponseEntity<GenericResponse<EkycSessionResponse>> uploadCccd(
            @RequestParam("frontImage") MultipartFile frontImage,
            @RequestParam("backImage") MultipartFile backImage,
            Principal principal) {
        UUID sessionId = UUID.fromString(principal.getName());
        EkycSessionResponse response = ekycService.uploadCccd(sessionId, frontImage, backImage);
        return ResponseEntity.ok(GenericResponse.success(response, "Trích xuất thông tin OCR từ CCCD thành công"));
    }

    @PostMapping("/confirm-ocr")
    public ResponseEntity<GenericResponse<Object>> confirmOcr(
            @RequestBody @Valid ConfirmOcrRequest request,
            Principal principal) {
        UUID sessionId = UUID.fromString(principal.getName());
        ekycService.confirmOcr(sessionId, request);
        return ResponseEntity.ok(GenericResponse.success("Xác nhận và lưu trữ thông tin đối soát OCR thành công"));
    }

    @PostMapping("/verify-face")
    public ResponseEntity<GenericResponse<Map<String, Object>>> verifyFace(
            @RequestParam("selfieImage") MultipartFile selfieImage,
            Principal principal) {
        UUID sessionId = UUID.fromString(principal.getName());
        Map<String, Object> result = ekycService.verifyFace(sessionId, selfieImage);
        return ResponseEntity.ok(GenericResponse.success(result, "Xác thực thực thể sống và so khớp khuôn mặt thành công"));
    }

    @PostMapping("/activate")
    public ResponseEntity<GenericResponse<Map<String, String>>> activate(
            @RequestBody @Valid ActivateRequest request,
            Principal principal) {
        UUID sessionId = UUID.fromString(principal.getName());
        Map<String, String> result = ekycService.activateAccount(sessionId, request);
        return ResponseEntity.ok(GenericResponse.success(result, "Kích hoạt tài khoản thanh toán thành công"));
    }
}
