package com.andres.course.claude.springboot.springai.app.services;

import com.andres.course.claude.springboot.springai.app.dto.ChatDto;
import com.andres.course.claude.springboot.springai.app.dto.CodeDto;
import com.andres.course.claude.springboot.springai.app.dto.CodeExplanationDto;
import com.andres.course.claude.springboot.springai.app.dto.GreetingDto;
import com.andres.course.claude.springboot.springai.app.dto.Requirement;

public interface ChatService {

    /** Envía el mensaje al modelo de chat y devuelve su respuesta. */
    ChatDto chat(ChatDto request);

    /** Pide al modelo un "hola mundo" con el nombre indicado, en alemán con su traducción al español. */
    GreetingDto greeting(String name);

    /** Responde una pregunta técnica actuando como experto en Java, Spring Boot y microservicios. */
    ChatDto expert(String question);

    /** Genera código Java / Spring Boot a partir de un requerimiento. */
    CodeDto generateCode(Requirement requirement);

    /** Explica un código en español, paso a paso y línea por línea. */
    CodeExplanationDto explainCode(String code);
}
