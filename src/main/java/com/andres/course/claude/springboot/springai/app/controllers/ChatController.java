package com.andres.course.claude.springboot.springai.app.controllers;

import com.andres.course.claude.springboot.springai.app.dto.ChatDto;
import com.andres.course.claude.springboot.springai.app.dto.GreetingDto;
import com.andres.course.claude.springboot.springai.app.services.ChatService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ChatDto chat(@Valid @RequestBody ChatDto request) {
        return chatService.chat(request);
    }

    // GET /api/chat/greeting?name=Andrés
    @GetMapping("/greeting")
    public GreetingDto greeting(@RequestParam
                                @NotBlank(message = "El nombre es obligatorio")
                                @Size(max = 50, message = "El nombre no puede superar los {max} caracteres")
                                String name) {
        return chatService.greeting(name);
    }
}
