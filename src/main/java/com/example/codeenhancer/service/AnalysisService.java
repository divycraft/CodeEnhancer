package com.example.codeenhancer.service;

import com.example.codeenhancer.model.AnalyzeRequest;
import com.example.codeenhancer.model.AnalyzeResponse;
import org.springframework.stereotype.Service;

@Service
public class AnalysisService {

    private final JavaAnalyzer javaAnalyzer;
    private final PythonAnalyzer pythonAnalyzer;

    public AnalysisService(JavaAnalyzer javaAnalyzer, PythonAnalyzer pythonAnalyzer) {
        this.javaAnalyzer = javaAnalyzer;
        this.pythonAnalyzer = pythonAnalyzer;
    }

    public AnalyzeResponse analyze(AnalyzeRequest request) {
        ComplexityResult result = switch (request.language().toLowerCase()) {
            case "java" -> javaAnalyzer.analyze(request.code());
            case "python" -> pythonAnalyzer.analyze(request.code());
            default -> ComplexityResult.unknown();
        };

        return new AnalyzeResponse(
                result.timeComplexity(),
                result.spaceComplexity(),
                request.code(),
                result.explanation()
        );
    }
}
