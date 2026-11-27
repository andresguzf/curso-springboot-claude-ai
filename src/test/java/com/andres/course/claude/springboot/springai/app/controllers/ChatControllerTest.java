package com.andres.course.claude.springboot.springai.app.controllers;

import com.andres.course.claude.springboot.springai.app.dto.ChatDto;
import com.andres.course.claude.springboot.springai.app.services.ChatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChatController.class)
class ChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ChatService chatService;

    @Test
    void chatDevuelveLaRespuestaDelModelo() throws Exception {
        when(chatService.chat(any())).thenReturn(new ChatDto("Hola", "¡Hola!"));

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message": "Hola"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hola"))
                .andExpect(jsonPath("$.reply").value("¡Hola!"));
    }

    @Test
    void chatSinMensajeResponde400ConElErrorDelCampo() throws Exception {
        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message": "  "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.message").value("El mensaje es obligatorio"));
    }

    @Test
    void chatSinOllamaResponde503() throws Exception {
        when(chatService.chat(any())).thenThrow(new ResourceAccessException("Connection refused"));

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message": "Hola"}
                                """))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.title").value("Modelo no disponible"));
    }
}
