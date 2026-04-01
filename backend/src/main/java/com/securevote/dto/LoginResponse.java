package com.securevote.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {

    private String token;
    private String voterId;
    private String fullName;
    private String walletAddress;
    private String blockchainIdentityHash;
}
