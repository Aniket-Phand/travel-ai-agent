package com.substring.agent.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.substring.agent.backend.service.ChatService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/chat")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ResponseEntity<String> chat(
        @RequestBody String message,
        @RequestParam(defaultValue = "default-session") String conversationId
    ) {
        System.out.println("Inside the chat controller | session: " + conversationId);
        return ResponseEntity.ok(chatService.chat(message, conversationId));
    }

    @GetMapping
    public ResponseEntity<String> chatGet(
        @RequestParam(required = false) String message,
        @RequestBody(required = false) String bodyMessage,
        @RequestParam(defaultValue = "default-session") String conversationId
    ) {
        String prompt = (message != null && !message.isBlank()) ? message : bodyMessage;
        System.out.println("Inside the chat controller | session: " + conversationId);
        return ResponseEntity.ok(chatService.chat(prompt, conversationId));
    }
}
