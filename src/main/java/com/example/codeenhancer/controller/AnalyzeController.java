package com.example.codeenhancer.controller;

import com.example.codeenhancer.model.AnalyzeRequest;
import com.example.codeenhancer.model.AnalyzeResponse;
import com.example.codeenhancer.service.AnalysisService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AnalyzeController {

    private final AnalysisService analysisService;

    public AnalyzeController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping("/analyze")
    public AnalyzeResponse analyze(@Valid @RequestBody AnalyzeRequest request) {
        return analysisService.analyze(request);
    }

    @GetMapping("/health")
    public String health() {
        return "Code Enhancer API is running!";
    }
}
