package com.securevote.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class VoteResultResponse {

    private Long pollId;
    private String pollTitle;
    private long totalVotes;
    private List<OptionResult> options;
    private boolean blockchainVerified;

    @Data
    public static class OptionResult {
        private final Long optionId;
        private final String label;
        private final long count;
    }
}
