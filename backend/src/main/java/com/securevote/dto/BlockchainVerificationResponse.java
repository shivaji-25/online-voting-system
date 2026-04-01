package com.securevote.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockchainVerificationResponse {
    private Boolean valid;
    private Long totalBlocks;
    private String message;
}
