package com.example.ss12_ss03.service.mock;

import org.springframework.stereotype.Service;

@Service
public class MockAmlService {

    public boolean checkAml(String fullName, String idCardNumber) {
        if (fullName != null) {
            String nameUpper = fullName.toUpperCase();
            if (nameUpper.contains("BLACKLIST") || nameUpper.contains("AML")) {
                return false;
            }
        }
        if (idCardNumber != null && idCardNumber.equals("000000000000")) {
            return false;
        }
        return true;
    }

    public boolean checkFraud(String phoneNumber, String idCardNumber) {
        if (phoneNumber != null && phoneNumber.contains("0999999999")) {
            return false;
        }
        return true;
    }
}
