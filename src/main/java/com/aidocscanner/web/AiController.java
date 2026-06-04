package com.aidocscanner.web;

import com.aidocscanner.ai.DocumentAnalysisService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AiController {

    private final DocumentAnalysisService documentAnalysisService;

    public AiController(DocumentAnalysisService documentAnalysisService) {
        this.documentAnalysisService = documentAnalysisService;
    }

    @PostMapping(value = "/api/analyze", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, String> analyze(@Valid @RequestBody AnalyzeRequest request) {
        String result = documentAnalysisService.analyze(request.documentText());
        return Map.of("analysis", result);
    }
}
