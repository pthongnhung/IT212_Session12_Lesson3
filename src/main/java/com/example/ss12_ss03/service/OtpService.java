package com.example.ss12_ss03.service;

import com.example.ss12_ss03.service.mock.MockNotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class OtpService {

    @Autowired(required = false)
    private StringRedisTemplate redisTemplate;

    @Autowired
    private MockNotificationService notificationService;

    private final Random random = new Random();

    private final Map<String, String> localOtpStore = new ConcurrentHashMap<>();
    private final Map<String, Long> localOtpExpiryStore = new ConcurrentHashMap<>();
    private final Map<String, Integer> localAttemptsStore = new ConcurrentHashMap<>();
    private final Map<String, Long> localLockStore = new ConcurrentHashMap<>();

    public void generateAndSendOtp(String phoneNumber) {
        if (isLocked(phoneNumber)) {
            long lockTimeLeft = getLockTimeLeft(phoneNumber);
            throw new IllegalStateException("Số điện thoại này đã bị khóa nhận OTP. Vui lòng thử lại sau " + lockTimeLeft + " giây.");
        }

        String otp = String.format("%06d", random.nextInt(1000000));
        saveOtp(phoneNumber, otp);
        notificationService.sendOtp(phoneNumber, otp);
    }

    public boolean verifyOtp(String phoneNumber, String otpCode) {
        if (isLocked(phoneNumber)) {
            throw new IllegalStateException("Số điện thoại này hiện đang bị khóa nhận OTP.");
        }

        String savedOtp = getSavedOtp(phoneNumber);
        if (savedOtp == null) {
            throw new IllegalArgumentException("Mã OTP đã hết hạn hoặc không tồn tại. Vui lòng yêu cầu mã mới.");
        }

        if (savedOtp.equals(otpCode)) {
            clearOtp(phoneNumber);
            return true;
        } else {
            int attempts = incrementAttempts(phoneNumber);
            if (attempts >= 3) {
                lockPhoneNumber(phoneNumber);
                throw new IllegalArgumentException("Nhập sai OTP quá 3 lần. Số điện thoại của bạn đã bị khóa nhận OTP trong 30 phút.");
            }
            throw new IllegalArgumentException("Mã OTP không chính xác. Bạn còn " + (3 - attempts) + " lần thử.");
        }
    }

    private void saveOtp(String phoneNumber, String otp) {
        try {
            if (redisTemplate != null) {
                redisTemplate.opsForValue().set("ekyc:otp:" + phoneNumber, otp, Duration.ofSeconds(120));
                redisTemplate.opsForValue().set("ekyc:otp:attempts:" + phoneNumber, "0", Duration.ofSeconds(120));
                return;
            }
        } catch (Exception e) {
            log.warn("Không kết nối được Redis, tự động chuyển sang lưu bộ nhớ trong (in-memory fallback)");
        }
        
        localOtpStore.put(phoneNumber, otp);
        localOtpExpiryStore.put(phoneNumber, System.currentTimeMillis() + 120000);
        localAttemptsStore.put(phoneNumber, 0);
    }

    private String getSavedOtp(String phoneNumber) {
        try {
            if (redisTemplate != null) {
                return redisTemplate.opsForValue().get("ekyc:otp:" + phoneNumber);
            }
        } catch (Exception e) {
            log.warn("Không kết nối được Redis, tự động dùng bộ nhớ trong");
        }

        Long expiry = localOtpExpiryStore.get(phoneNumber);
        if (expiry == null || System.currentTimeMillis() > expiry) {
            localOtpStore.remove(phoneNumber);
            localOtpExpiryStore.remove(phoneNumber);
            localAttemptsStore.remove(phoneNumber);
            return null;
        }
        return localOtpStore.get(phoneNumber);
    }

    private void clearOtp(String phoneNumber) {
        try {
            if (redisTemplate != null) {
                redisTemplate.delete("ekyc:otp:" + phoneNumber);
                redisTemplate.delete("ekyc:otp:attempts:" + phoneNumber);
                return;
            }
        } catch (Exception e) {
            log.warn("Không kết nối được Redis, tự động dùng bộ nhớ trong");
        }

        localOtpStore.remove(phoneNumber);
        localOtpExpiryStore.remove(phoneNumber);
        localAttemptsStore.remove(phoneNumber);
    }

    private int incrementAttempts(String phoneNumber) {
        try {
            if (redisTemplate != null) {
                Long val = redisTemplate.opsForValue().increment("ekyc:otp:attempts:" + phoneNumber);
                return val != null ? val.intValue() : 1;
            }
        } catch (Exception e) {
            log.warn("Không kết nối được Redis, tự động dùng bộ nhớ trong");
        }

        int attempts = localAttemptsStore.getOrDefault(phoneNumber, 0) + 1;
        localAttemptsStore.put(phoneNumber, attempts);
        return attempts;
    }

    private void lockPhoneNumber(String phoneNumber) {
        try {
            if (redisTemplate != null) {
                redisTemplate.opsForValue().set("ekyc:otp:lock:" + phoneNumber, "true", Duration.ofMinutes(30));
                redisTemplate.delete("ekyc:otp:" + phoneNumber);
                redisTemplate.delete("ekyc:otp:attempts:" + phoneNumber);
                return;
            }
        } catch (Exception e) {
            log.warn("Không kết nối được Redis, tự động dùng bộ nhớ trong");
        }

        localLockStore.put(phoneNumber, System.currentTimeMillis() + 1800000); // 30 mins
        localOtpStore.remove(phoneNumber);
        localOtpExpiryStore.remove(phoneNumber);
        localAttemptsStore.remove(phoneNumber);
    }

    private boolean isLocked(String phoneNumber) {
        try {
            if (redisTemplate != null) {
                return Boolean.TRUE.equals(redisTemplate.hasKey("ekyc:otp:lock:" + phoneNumber));
            }
        } catch (Exception e) {
            log.warn("Không kết nối được Redis, tự động dùng bộ nhớ trong");
        }

        Long lockExpiry = localLockStore.get(phoneNumber);
        if (lockExpiry == null) {
            return false;
        }
        if (System.currentTimeMillis() > lockExpiry) {
            localLockStore.remove(phoneNumber);
            return false;
        }
        return true;
    }

    private long getLockTimeLeft(String phoneNumber) {
        try {
            if (redisTemplate != null) {
                Long expire = redisTemplate.getExpire("ekyc:otp:lock:" + phoneNumber);
                return expire != null && expire > 0 ? expire : 0;
            }
        } catch (Exception e) {
            log.warn("Không kết nối được Redis, tự động dùng bộ nhớ trong");
        }

        Long lockExpiry = localLockStore.get(phoneNumber);
        if (lockExpiry == null) {
            return 0;
        }
        long left = (lockExpiry - System.currentTimeMillis()) / 1000;
        return left > 0 ? left : 0;
    }
}
