package com.aidocscanner.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnalyzeRequest(
        @NotBlank
        @Size(max = 10000)
        String documentText
) {
}
