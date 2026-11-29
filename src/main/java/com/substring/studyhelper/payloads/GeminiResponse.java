package com.substring.studyhelper.payloads;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeminiResponse(
        String id,
        String status,
        String model,
        List<Step> steps,
        GeminiUsage usage
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Step(
            String type,
            List<Content> content
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Content(
            String type,
            String text
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GeminiUsage(
            @JsonProperty("total_tokens")
            int totalTokens,
            @JsonProperty("total_input_tokens")
            int totalInputTokens,
            @JsonProperty("total_output_tokens")
            int totalOutputTokens
    ) {
    }
}
