package com.example.codeenhancer.model;

public record AnalyzeResponse(
        String timeComplexity,
        String spaceComplexity,
        String optimizedCode,
        String explanation
) {
}
