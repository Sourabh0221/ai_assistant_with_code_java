package com.substring.studyhelper.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.substring.studyhelper.constants.AppConstant;
import com.substring.studyhelper.payloads.ChatResponse;
import com.substring.studyhelper.payloads.Choice;
import com.substring.studyhelper.payloads.GeminiRequest;
import com.substring.studyhelper.payloads.GeminiResponse;
import com.substring.studyhelper.payloads.Message;
import com.substring.studyhelper.payloads.Usage;
import com.substring.studyhelper.service.AiClient;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class GeminiClient implements AiClient {

    private final String apiKey;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public GeminiClient(String apiKey) {
        this.apiKey = apiKey;
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public ChatResponse chat(List<Message> messages) {
        try {
            GeminiRequest geminiRequest = createGeminiRequest(messages);
            String json = objectMapper.writeValueAsString(geminiRequest);
            HttpRequest request = createHttpRequest(json);

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            validateResponse(response);

            GeminiResponse geminiResponse = objectMapper.readValue(response.body(), GeminiResponse.class);

            return toChatResponse(geminiResponse);
        } catch (Exception e) {
            throw new RuntimeException("Failed to call Gemini API", e);
        }
    }

    private GeminiRequest createGeminiRequest(List<Message> messages) {
        List<GeminiRequest.Input> input = messages.stream()
                .map(message -> new GeminiRequest.Input(
                        mapType(message.role()),
                        List.of(new GeminiRequest.Part("text", message.content()))
                ))
                .toList();
        return new GeminiRequest(AppConstant.GEMINI_MODEL, input);
    }

    private String mapType(String role) {
        return switch (role) {
            case "assistant" -> "model_output";
            default -> "user_input";
        };
    }

    private HttpRequest createHttpRequest(String json) {
        return HttpRequest.newBuilder()
                .uri(URI.create(AppConstant.GEMINI_API_URL))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .header("Api-Revision", AppConstant.GEMINI_API_REVISION)
                .timeout(Duration.ofSeconds(30))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
    }

    private void validateResponse(HttpResponse<String> response) {
        if (response.statusCode() != 200) {
            throw new RuntimeException("Gemini API returned status " + response.statusCode()
                    + ": " + response.body());
        }
    }

    private ChatResponse toChatResponse(GeminiResponse geminiResponse) {
        String text = extractText(geminiResponse);
        Usage usage = mapUsage(geminiResponse.usage());

        Choice choice = new Choice(0, new Message("assistant", text), "stop");
        return new ChatResponse(geminiResponse.id(), geminiResponse.model(), List.of(choice), usage);
    }

    private String extractText(GeminiResponse geminiResponse) {
        if (geminiResponse.steps() == null) {
            return "";
        }
        return geminiResponse.steps().stream()
                .filter(step -> "model_output".equals(step.type()))
                .flatMap(step -> step.content() == null ? Stream.empty() : step.content().stream())
                .filter(content -> "text".equals(content.type()))
                .map(GeminiResponse.Content::text)
                .collect(Collectors.joining("\n"));
    }

    private Usage mapUsage(GeminiResponse.GeminiUsage geminiUsage) {
        if (geminiUsage == null) {
            return new Usage(0, 0, 0);
        }
        return new Usage(geminiUsage.totalInputTokens(), geminiUsage.totalOutputTokens(), geminiUsage.totalTokens());
    }
}
