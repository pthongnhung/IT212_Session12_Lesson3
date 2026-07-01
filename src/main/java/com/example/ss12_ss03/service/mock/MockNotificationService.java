package com.example.ss12_ss03.service.mock;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MockNotificationService {

    public void sendOtp(String phoneNumber, String otpCode) {
        log.info("=================================================");
        log.info("MOCK SMS SERVICE: Gửi OTP thành công!");
        log.info("Đến số điện thoại: {}", phoneNumber);
        log.info("Mã OTP eKYC: {} (Có hiệu lực trong 120 giây)", otpCode);
        log.info("=================================================");
    }

    public void sendWelcomeMessage(String email, String fullName, String accountNumber) {
        log.info("=================================================");
        log.info("MOCK EMAIL SERVICE: Chúc mừng mở tài khoản thành công!");
        log.info("Đến Email: {}", email);
        log.info("Kính gửi khách hàng: {}", fullName);
        log.info("ABC Bank trân trọng thông báo số tài khoản thanh toán mới của Quý khách là: {}", accountNumber);
        log.info("Vui lòng đăng nhập ứng dụng Mobile Banking App để thiết lập và giao dịch.");
        log.info("Cảm ơn Quý khách đã tin dùng dịch vụ của ABC Bank!");
        log.info("=================================================");
    }
}
