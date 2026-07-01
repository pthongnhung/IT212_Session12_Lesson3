package com.example.ss12_ss03.service.mock;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.Random;

@Service
public class MockFaceMatchingService {

    private final Random random = new Random();

    public double matchFace(MultipartFile selfieImage) {
        try {
            // Giả lập thời gian xử lý sinh trắc học
            Thread.sleep(500 + random.nextInt(500));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        if (selfieImage.isEmpty()) {
            throw new IllegalArgumentException("Ảnh quét khuôn mặt không được để trống");
        }

        String filename = selfieImage.getOriginalFilename();
        if (filename != null) {
            if (filename.toLowerCase().contains("low_match")) {
                return 70.0;
            }
            if (filename.toLowerCase().contains("unmatched")) {
                return 40.0;
            }
        }
        
        return 88.0 + random.nextDouble() * 10.0;
    }
}
