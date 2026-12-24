package com.andres.course.claude.springboot.springai.app.controllers;

import com.andres.course.claude.springboot.springai.app.dto.ChatDto;
import com.andres.course.claude.springboot.springai.app.dto.CodeDto;
import com.andres.course.claude.springboot.springai.app.dto.CodeExplanationDto;
import com.andres.course.claude.springboot.springai.app.dto.GreetingDto;
import com.andres.course.claude.springboot.springai.app.dto.Requirement;
import com.andres.course.claude.springboot.springai.app.services.ChatService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.MediaType;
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

    // POST /api/chat/expert con la pregunta como texto plano en el body (Content-Type: text/plain)
    @PostMapping(path = "/expert", consumes = MediaType.TEXT_PLAIN_VALUE)
    public ChatDto expert(@RequestBody
                          @NotBlank(message = "La pregunta es obligatoria")
                          @Size(max = 2000, message = "La pregunta no puede superar los {max} caracteres")
                          String question) {
        return chatService.expert(question);
    }

    @PostMapping(path = "/code", produces = MediaType.APPLICATION_JSON_VALUE)
    public CodeDto generateCode(@Valid @RequestBody Requirement requirement) {
        return chatService.generateCode(requirement);
    }

    // POST /api/chat/explain con el código como texto plano en el body (Content-Type: text/plain)
    @PostMapping(path = "/explain", consumes = MediaType.TEXT_PLAIN_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public CodeExplanationDto explainCode(@RequestBody
                                          @NotBlank(message = "El código es obligatorio")
                                          @Size(max = 2000, message = "El código no puede superar los {max} caracteres")
                                          String code) {
        return chatService.explainCode(code);
    }
}
