package com.example.codeenhancer.model;

import jakarta.validation.constraints.NotBlank;

public record AnalyzeRequest(
        @NotBlank String code,
        @NotBlank String language
) {
}
