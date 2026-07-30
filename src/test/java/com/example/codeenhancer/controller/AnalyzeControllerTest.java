package com.example.codeenhancer.controller;

import com.example.codeenhancer.model.AnalyzeResponse;
import com.example.codeenhancer.service.AnalysisService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AnalyzeController.class)
class AnalyzeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnalysisService analysisService;

    @Test
    void health_whenCalled_returns200WithRunningMessage() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Code Enhancer API is running!"));
    }

    @Test
    void analyze_withValidJavaRequest_returns200WithAllFields() throws Exception {
        when(analysisService.analyze(any())).thenReturn(new AnalyzeResponse(
                "O(n^2)", "O(1)", "// optimized", "explanation"));

        String requestBody = """
                {
                  "code": "for (int i = 0; i < n; i++) {}",
                  "language": "java"
                }
                """;

        mockMvc.perform(post("/api/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timeComplexity").exists())
                .andExpect(jsonPath("$.spaceComplexity").exists())
                .andExpect(jsonPath("$.optimizedCode").exists())
                .andExpect(jsonPath("$.explanation").exists());
    }

    @Test
    void analyze_withMissingCode_returns400() throws Exception {
        String requestBody = """
                {
                  "language": "java"
                }
                """;

        mockMvc.perform(post("/api/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void analyze_withBlankLanguage_returns400() throws Exception {
        String requestBody = """
                {
                  "code": "print(1)",
                  "language": ""
                }
                """;

        mockMvc.perform(post("/api/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void analyze_withValidPythonRequest_returns200() throws Exception {
        when(analysisService.analyze(any())).thenReturn(new AnalyzeResponse(
                "O(n)", "O(1)", "# optimized", "explanation"));

        String requestBody = """
                {
                  "code": "for i in range(n): pass",
                  "language": "python"
                }
                """;

        mockMvc.perform(post("/api/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk());
    }
}
