package com.securevote.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@Builder
public class PollResponse {

    private Long id;
    private String title;
    private String description;
    private String code;
    private String status;
    private List<OptionDto> options;
    private Instant startTime;
    private Instant endTime;

    @Data
    @AllArgsConstructor
    public static class OptionDto {
        private final Long id;
        private final String label;
        private final Integer displayOrder;
        private final CandidateDto candidate;
    }

    @Data
    @Builder
    public static class CandidateDto {
        private final Long id;
        private final String name;
        private final String partyName;
        private final String partySymbol;
        private final String photoUrl;
        private final String description;
    }
}
