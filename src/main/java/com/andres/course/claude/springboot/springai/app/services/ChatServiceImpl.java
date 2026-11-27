package com.andres.course.claude.springboot.springai.app.services;

import com.andres.course.claude.springboot.springai.app.dto.ChatDto;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

@Service
public class ChatServiceImpl implements ChatService {

    // Spring AI autoconfigura el ChatModel de Ollama (spring.ai.ollama.* en application.properties).
    private final ChatModel chatModel;

    public ChatServiceImpl(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public ChatDto chat(ChatDto request) {
        String reply = chatModel.call(request.message().strip());
        return new ChatDto(request.message(), reply);
    }
}
