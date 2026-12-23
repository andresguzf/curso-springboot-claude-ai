package com.andres.course.claude.springboot.springai.app.services;

import com.andres.course.claude.springboot.springai.app.dto.ChatDto;
import com.andres.course.claude.springboot.springai.app.dto.GreetingDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatServiceImplTest {

    // Se mockea el ChatModel y se usa un ChatClient real encima, así se prueba la cadena completa.
    @Mock
    private ChatModel chatModel;

    private ChatServiceImpl chatService;

    @BeforeEach
    void setUp() {
        chatService = new ChatServiceImpl(ChatClient.builder(chatModel));
    }

    @Test
    void chatEnviaElMensajeSinEspaciosYDevuelveLaRespuesta() {
        // En Spring AI 2.0, ChatClient parte de las opciones por defecto del modelo.
        when(chatModel.getOptions()).thenReturn(ChatOptions.builder().build());
        when(chatModel.call(any(Prompt.class))).thenReturn(
                new ChatResponse(List.of(new Generation(new AssistantMessage("¡Hola! ¿En qué te ayudo?")))));

        ChatDto result = chatService.chat(new ChatDto("  Hola  ", null));

        ArgumentCaptor<Prompt> prompt = ArgumentCaptor.forClass(Prompt.class);
        verify(chatModel).call(prompt.capture());
        assertThat(prompt.getValue().getUserMessage().getText()).isEqualTo("Hola");
        assertThat(result.reply()).isEqualTo("¡Hola! ¿En qué te ayudo?");
        assertThat(result.message()).isEqualTo("  Hola  ");
    }

    @Test
    void greetingEnviaElSystemPromptYElNombreEnElUserPrompt() {
        when(chatModel.getOptions()).thenReturn(ChatOptions.builder().build());
        when(chatModel.call(any(Prompt.class))).thenReturn(
                new ChatResponse(List.of(new Generation(new AssistantMessage("Bonjour le monde, Andrés !")))));

        GreetingDto result = chatService.greeting(" Andrés ");

        ArgumentCaptor<Prompt> prompt = ArgumentCaptor.forClass(Prompt.class);
        verify(chatModel).call(prompt.capture());
        assertThat(prompt.getValue().getSystemMessage().getText())
                .contains("aleman", "traducción");
        assertThat(prompt.getValue().getUserMessage().getText())
                .isEqualTo("Dime hola mundo con mi nombre: Andrés");
        assertThat(result.reply()).isEqualTo("Bonjour le monde, Andrés !");
    }

    @Test
    void expertEnviaElSystemPromptDeExpertoYLaPreguntaSinAlterar() {
        when(chatModel.getOptions()).thenReturn(ChatOptions.builder().build());
        when(chatModel.call(any(Prompt.class))).thenReturn(
                new ChatResponse(List.of(new Generation(new AssistantMessage("Es una clase inmutable.")))));

        // Las llaves del código Java no deben interpretarse como variables de plantilla.
        String question = "¿Qué hace record Punto(int x) { } y {name}?";
        ChatDto result = chatService.expert("  " + question + "  ");

        ArgumentCaptor<Prompt> prompt = ArgumentCaptor.forClass(Prompt.class);
        verify(chatModel).call(prompt.capture());
        assertThat(prompt.getValue().getSystemMessage().getText()).isEqualTo(
                "Eres un experto en Java y en Spring Boot, microservicios también. Responde de forma clara y simple.");
        assertThat(prompt.getValue().getUserMessage().getText()).isEqualTo(question);
        assertThat(result.reply()).isEqualTo("Es una clase inmutable.");
    }
}
