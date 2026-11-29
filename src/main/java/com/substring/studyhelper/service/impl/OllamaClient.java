package com.substring.studyhelper.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.substring.studyhelper.constants.AppConstant;
import com.substring.studyhelper.payloads.ChatRequest;
import com.substring.studyhelper.payloads.ChatResponse;
import com.substring.studyhelper.payloads.Message;
import com.substring.studyhelper.service.AiClient;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class OllamaClient implements AiClient {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public OllamaClient() {
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public ChatResponse chat(List<Message> messages) {
        try {
            ChatRequest chatRequest = new ChatRequest(AppConstant.OLLAMA_MODEL, messages);
            String json = objectMapper.writeValueAsString(chatRequest);
            HttpRequest request = createHttpRequest(json);

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            validateResponse(response);

            return objectMapper.readValue(response.body(), ChatResponse.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to call Ollama API", e);
        }
    }

    private HttpRequest createHttpRequest(String json) {
        return HttpRequest.newBuilder()
                .uri(URI.create(AppConstant.OLLAMA_API_URL))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(120))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
    }

    private void validateResponse(HttpResponse<String> response) {
        if (response.statusCode() != 200) {
            throw new RuntimeException("Ollama API returned status " + response.statusCode()
                    + ": " + response.body());
        }
    }
}
