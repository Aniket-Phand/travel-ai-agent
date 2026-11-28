package com.substring.agent.backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;

import lombok.RequiredArgsConstructor;
import com.substring.agent.backend.service.ChatService;

@RestController 
@RequestMapping("/chat")
@RequiredArgsConstructor 
public class ChatController {

    private final ChatService chatService;

    @GetMapping
    public ResponseEntity<String> chat(@RequestBody String message){
        System.out.println("Inside the chat controller");
        return ResponseEntity.ok(chatService.chat(message));
    }
}
