package com.andres.course.claude.springboot.springai.app.services;

import com.andres.course.claude.springboot.springai.app.dto.ChatDto;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ChatServiceImpl implements ChatService {

    private final ChatClient chatClient;

    // Spring AI autoconfigura el ChatClient.Builder sobre el ChatModel de Ollama
    // (spring.ai.ollama.* en application.properties). El builder es prototype: se construye una vez.
    public ChatServiceImpl(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @Override
    public ChatDto chat(ChatDto request) {
        String reply = chatClient.prompt()
                .user(request.message().strip())
                .call()
                .content();
        return new ChatDto(request.message(), reply);
    }
}
