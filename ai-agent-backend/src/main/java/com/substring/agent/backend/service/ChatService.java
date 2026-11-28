package com.substring.agent.backend.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatClient chatClient;

    public String chat(String query) {
        // Using the chatClient to send the query and get a Response
        return chatClient
            .prompt()
            .user(query)
            .call()
            .content();
    }
}
