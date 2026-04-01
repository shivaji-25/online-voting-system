package com.securevote.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class PollCreateRequest {

    @NotBlank
    private String title;

    private String description;

    @Size(min = 2)
    private List<String> options;
}
