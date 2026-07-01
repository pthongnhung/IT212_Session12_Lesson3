package com.example.ss12_ss03.service.mock;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class MockOcrService {

    private final Random random = new Random();

    public Map<String, Object> performOcr(MultipartFile frontImage, MultipartFile backImage) {
        // Giả lập thời gian xử lý < 5s theo NFR-02 (OCR)
        try {
            Thread.sleep(1000 + random.nextInt(1000));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        if (frontImage.isEmpty() || backImage.isEmpty()) {
            throw new IllegalArgumentException("Ảnh giấy tờ tùy thân không được để trống");
        }

        String frontName = frontImage.getOriginalFilename();
        if (frontName != null && (frontName.toLowerCase().contains("blurry") || frontName.toLowerCase().contains("dark"))) {
            throw new IllegalArgumentException("Chất lượng ảnh thô không đạt: Ảnh bị mờ hoặc lóa sáng. Vui lòng chụp lại");
        }

        Map<String, Object> result = new HashMap<>();
        
        if (frontName != null && frontName.contains("NguyenVanA")) {
            result.put("idCardNumber", "034206001234");
            result.put("fullName", "NGUYEN VAN A");
            result.put("dob", LocalDate.of(1995, 8, 15));
            result.put("gender", "Nam");
            result.put("hometown", "Phường Hàng Trống, Quận Hoàn Kiếm, Hà Nội");
            result.put("permanentAddress", "12 Hàng Trống, Quận Hoàn Kiếm, Hà Nội");
            result.put("idCardIssuedDate", LocalDate.of(2021, 5, 20));
            result.put("idCardIssuedPlace", "Cục Cảnh sát Quản lý hành chính về trật tự xã hội");
        } else {
            long num = 100000000000L + (long)(random.nextDouble() * 899999999999L);
            result.put("idCardNumber", String.valueOf(num));
            result.put("fullName", "TRAN THI MAI");
            result.put("dob", LocalDate.of(1998, 3, 24));
            result.put("gender", "Nữ");
            result.put("hometown", "Xã Hải Triều, Huyện Tiên Lữ, Hưng Yên");
            result.put("permanentAddress", "Thôn Triều Hải, Huyện Tiên Lữ, Hưng Yên");
            result.put("idCardIssuedDate", LocalDate.of(2022, 10, 12));
            result.put("idCardIssuedPlace", "Cục Cảnh sát Quản lý hành chính về trật tự xã hội");
        }
        return result;
    }
}
