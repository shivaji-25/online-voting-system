package com.securevote.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank
    private String voterId;

    @NotBlank
    private String password;
}
