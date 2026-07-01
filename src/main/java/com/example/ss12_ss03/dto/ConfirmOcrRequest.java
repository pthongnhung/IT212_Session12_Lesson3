package com.example.ss12_ss03.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ConfirmOcrRequest {
    @NotBlank(message = "Địa chỉ hiện tại không được để trống")
    private String currentAddress;

    @NotBlank(message = "Nghề nghiệp không được để trống")
    private String occupation;

    private String gender;
}
