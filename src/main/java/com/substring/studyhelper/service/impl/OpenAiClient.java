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

public class OpenAiClient implements AiClient {

    private final String apiKey;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public OpenAiClient(String apiKey)
    {
        this.apiKey= apiKey;
        this.httpClient= HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        this.objectMapper=new ObjectMapper();
    }


    @Override
    public ChatResponse chat(List<Message> messages) {

        try{
            ChatRequest chatRequest = createChatRequest(messages);
            String json = serialize(chatRequest);
            HttpRequest request = createHttpRequest(json);

            HttpResponse<String> response = sendHttpRequest(request);

            validateResponse(response);

            return deserializeResponse(response.body());
        } catch (Exception e) {
            throw new RuntimeException("Failed to call OpenAI API", e);
        }
    }

    private ChatRequest createChatRequest(List<Message> messages) {
        return new ChatRequest(AppConstant.MODEL, messages);
    }

    private String serialize(ChatRequest chatRequest) throws IOException {
        return objectMapper.writeValueAsString(chatRequest);
    }

    private HttpRequest createHttpRequest(String json) {
        return HttpRequest.newBuilder()
                .uri(URI.create(AppConstant.API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .timeout(Duration.ofSeconds(30))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
    }

    private HttpResponse<String> sendHttpRequest(HttpRequest request) throws IOException, InterruptedException {
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private void validateResponse(HttpResponse<String> response) {
        if (response.statusCode() != 200) {
            throw new RuntimeException("OpenAI API returned status " + response.statusCode()
                    + ": " + response.body());
        }
    }

    private ChatResponse deserializeResponse(String body) throws IOException {
        return objectMapper.readValue(body, ChatResponse.class);
    }
}
