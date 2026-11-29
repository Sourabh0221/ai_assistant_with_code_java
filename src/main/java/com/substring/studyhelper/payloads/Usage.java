package com.substring.studyhelper.payloads;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Usage(
        @JsonProperty("prompt_token")
        int promptToken,
        @JsonProperty("completion_token")
        int completionToken,
        @JsonProperty("total_token")
        int totalToken
) {
}
