package com.andres.course.claude.springboot.springai.app.services;

import com.andres.course.claude.springboot.springai.app.dto.ChatDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.model.ChatModel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatServiceImplTest {

    @Mock
    private ChatModel chatModel;

    @InjectMocks
    private ChatServiceImpl chatService;

    @Test
    void chatEnviaElMensajeSinEspaciosYDevuelveLaRespuesta() {
        when(chatModel.call("Hola")).thenReturn("¡Hola! ¿En qué te ayudo?");

        ChatDto result = chatService.chat(new ChatDto("  Hola  ", null));

        verify(chatModel).call("Hola");
        assertThat(result.reply()).isEqualTo("¡Hola! ¿En qué te ayudo?");
        assertThat(result.message()).isEqualTo("  Hola  ");
    }
}
