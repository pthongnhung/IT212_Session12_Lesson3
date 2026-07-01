package com.example.ss12_ss03.service.mock;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.Random;

@Service
public class MockLivenessService {

    private final Random random = new Random();

    public boolean checkLiveness(MultipartFile selfieImage) {
        try {
            Thread.sleep(500 + random.nextInt(500));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        if (selfieImage.isEmpty()) {
            throw new IllegalArgumentException("Ảnh quét khuôn mặt không được để trống");
        }

        String filename = selfieImage.getOriginalFilename();
        if (filename != null && (filename.toLowerCase().contains("fake") || filename.toLowerCase().contains("cheat"))) {
            return false;
        }
        
        return true;
    }
}
