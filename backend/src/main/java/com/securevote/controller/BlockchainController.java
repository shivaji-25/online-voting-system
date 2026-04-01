package com.securevote.controller;

import com.securevote.dto.BlockchainVerificationResponse;
import com.securevote.service.BlockchainService;
import com.securevote.repository.BlockchainBlockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/blockchain")
@RequiredArgsConstructor
public class BlockchainController {

    private final BlockchainService blockchainService;
    private final BlockchainBlockRepository blockRepository;

    @GetMapping("/verify")
    public ResponseEntity<BlockchainVerificationResponse> verifyChain() {
        boolean valid = blockchainService.verifyChain();
        long totalBlocks = blockRepository.count();
        
        return ResponseEntity.ok(BlockchainVerificationResponse.builder()
                .valid(valid)
                .totalBlocks(totalBlocks)
                .message(valid ? "Blockchain integrity verified" : "Blockchain integrity compromised")
                .build());
    }
}
