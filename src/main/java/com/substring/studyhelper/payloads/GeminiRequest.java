package com.substring.studyhelper.payloads;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeminiRequest(
        String model,
        List<Input> input
) {
    public record Input(
            String type,
            List<Part> content
    ) {
    }

    public record Part(
            String type,
            String text
    ) {
    }
}
