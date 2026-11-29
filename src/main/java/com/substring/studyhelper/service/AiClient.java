package com.substring.studyhelper.service;

import com.substring.studyhelper.payloads.ChatResponse;
import com.substring.studyhelper.payloads.Message;

import java.util.List;

public interface AiClient {

    ChatResponse chat(List<Message> messages);
}
