package com.substring.studyhelper.payloads;

import java.util.List;

public record ChatRequest(String model, List<Message> messages) {
}
