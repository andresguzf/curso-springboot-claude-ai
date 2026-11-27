package com.andres.course.claude.springboot.springai.app.services;

import com.andres.course.claude.springboot.springai.app.dto.ChatDto;
import com.andres.course.claude.springboot.springai.app.dto.GreetingDto;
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
                .system("Responde siempre en ingles, max 10 lineas, resumido, iniciando con un saludos con emoticon y el dia de la semana, sin estructura MD.")
                .user(request.message().strip())
                .call()
                .content();
        return new ChatDto(request.message(), reply);
    }

    @Override
    public GreetingDto greeting(String name) {
        String reply = chatClient.prompt()
                .system("Responde siempre en aleman y en 5 sola línea, y abajo su traducción con las lineas segun correspondan, al español, sin estructura MD.")
                // El nombre entra como parámetro de la plantilla {name}, no concatenado a mano.
                .user(user -> user.text("Dime hola mundo con mi nombre: {name}")
                        .param("name", name.strip()))
                .call()
                .content();
        return new GreetingDto(name, reply);
    }
}
