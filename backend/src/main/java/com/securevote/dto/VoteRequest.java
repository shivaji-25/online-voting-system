package com.securevote.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VoteRequest {

    @NotNull
    private Long pollId;

    @NotNull
    private Long optionId;
}
