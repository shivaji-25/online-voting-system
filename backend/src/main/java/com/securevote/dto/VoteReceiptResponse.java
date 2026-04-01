package com.securevote.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoteReceiptResponse {
    private Long voteId;
    private String voteHash;
    private Long blockchainBlockId;
    private String blockHash;
    private Long pollId;
    private String pollTitle;
    private Instant votedAt;
    private Boolean verified;
}
