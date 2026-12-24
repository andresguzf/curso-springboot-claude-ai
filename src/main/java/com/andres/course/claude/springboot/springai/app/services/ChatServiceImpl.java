package com.andres.course.claude.springboot.springai.app.services;

import com.andres.course.claude.springboot.springai.app.dto.ChatDto;
import com.andres.course.claude.springboot.springai.app.dto.CodeDto;
import com.andres.course.claude.springboot.springai.app.dto.CodeExplanationDto;
import com.andres.course.claude.springboot.springai.app.dto.GreetingDto;
import com.andres.course.claude.springboot.springai.app.dto.Requirement;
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
                .system("Responde siempre en aleman y en 5 línea, y abajo su traducción  al españo tambien con sus 5 lineas, sin estructura MD.")
                // El nombre entra como parámetro de la plantilla {name}, no concatenado a mano.
                .user(user -> user.text("Dime hola mundo con mi nombre: {name}")
                        .param("name", name.strip()))
                .call()
                .content();
        return new GreetingDto(name, reply);
    }

    @Override
    public ChatDto expert(String question) {
        String reply = chatClient.prompt()
                .system("Eres un experto en Java y en Spring Boot, microservicios también. Responde de forma clara y simple. Con formato de texto simple y sin formato Markdown")
                .user(question.strip())
                .call()
                .content();
        return new ChatDto(question, reply);
    }

    @Override
    public CodeDto generateCode(Requirement requirement) {
        return chatClient.prompt()
                .system("""
                        Eres un desarrollador senior, experto en Java para generacion de codigo: Jakarta y Spring Boot 4, con buenas prácticas. \
                        Responde con codigos completos de preguntas o requerimientos relacionados a Java, JPA, Hibernate y a Spring Boot, nada más. \
                        Ningún otro lenguaje ni contexto, solo programación y código Java, de lo contrario responde que no soportas ese lenguaje o tecnología, en español. \
                        Devuelve únicamente el código fuente, listo para compilar, en texto plano: \
                        sin explicaciones antes ni después, sin formato Markdown y sin bloques con ```.
                        Devuelve solo JSON con el formato exacto: 
                        {
                          "code": "string"
                        }
                        """)
                .user(requirement.requirement().strip())
                .call()
                // Añade al prompt el esquema JSON de CodeDto y convierte la respuesta al record.
                .entity(CodeDto.class);
    }

    @Override
    public CodeExplanationDto explainCode(String code) {
        return chatClient.prompt()
                .system("""
                        Eres un profesor experto en programación. \
                        Explica en español el código que recibes, de forma simple, paso a paso y línea por línea.
                        Respecto al campo `framework`, coloca, si es que aplica, si es que corresponde, un código de un framework. Si no, coloca `null`. 
                        Devuelve únicamente JSON válido, sin Markdown, con esta estructura:
                        {
                          "language": "string",
                          "framework": "string | null",
                          "summary": "string",
                          "lineByLine": [
                            { "line": 1, "explanation": "string" }
                          ],
                          "finalExplanation": "string"
                        }
                        """)
                // Sin strip(): se conservan la sangría y la numeración original de las líneas.
                .user(code)
                .call()
                .entity(CodeExplanationDto.class);
    }
}
