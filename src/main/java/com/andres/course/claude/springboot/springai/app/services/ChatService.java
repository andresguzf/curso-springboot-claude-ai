package com.andres.course.claude.springboot.springai.app.services;

import com.andres.course.claude.springboot.springai.app.dto.ChatDto;

public interface ChatService {

    /** Envía el mensaje al modelo de chat y devuelve su respuesta. */
    ChatDto chat(ChatDto request);
}
