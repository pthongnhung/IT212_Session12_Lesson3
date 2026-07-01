package com.example.ss12_ss03.service.mock;

import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class MockCoreBankingService {

    private final Random random = new Random();

    public Map<String, String> createCifAndAccount(String fullName, String idCardNumber, String phoneNumber, String email) {
        try {
            Thread.sleep(2000 + random.nextInt(1000));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        if (fullName != null && fullName.toUpperCase().contains("TIMEOUT")) {
            throw new RuntimeException("Core Banking Connection Timeout Exception");
        }

        Map<String, String> response = new HashMap<>();
        String cif = String.valueOf(10000000 + random.nextInt(90000000));
        String accountNum = "0" + (100000000 + random.nextInt(900000000));
        
        response.put("cif", cif);
        response.put("accountNumber", accountNum);
        
        return response;
    }
}
