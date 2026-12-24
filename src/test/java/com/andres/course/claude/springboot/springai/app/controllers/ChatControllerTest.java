package com.andres.course.claude.springboot.springai.app.controllers;

import com.andres.course.claude.springboot.springai.app.dto.ChatDto;
import com.andres.course.claude.springboot.springai.app.dto.CodeDto;
import com.andres.course.claude.springboot.springai.app.dto.CodeExplanationDto;
import com.andres.course.claude.springboot.springai.app.dto.GreetingDto;
import com.andres.course.claude.springboot.springai.app.dto.LineExplanationDto;
import com.andres.course.claude.springboot.springai.app.dto.Requirement;
import com.andres.course.claude.springboot.springai.app.services.ChatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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

    @Test
    void greetingDevuelveElSaludoDelModelo() throws Exception {
        when(chatService.greeting("Andrés")).thenReturn(new GreetingDto("Andrés", "Bonjour le monde, Andrés !"));

        mockMvc.perform(get("/api/chat/greeting").param("name", "Andrés"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Andrés"))
                .andExpect(jsonPath("$.reply").value("Bonjour le monde, Andrés !"));
    }

    @Test
    void greetingConNombreVacioResponde400() throws Exception {
        mockMvc.perform(get("/api/chat/greeting").param("name", " "))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(chatService);
    }

    @Test
    void expertRecibeTextoPlanoYDevuelveLaRespuesta() throws Exception {
        when(chatService.expert("¿Qué es un bean?"))
                .thenReturn(new ChatDto("¿Qué es un bean?", "Un objeto gestionado por Spring."));

        mockMvc.perform(post("/api/chat/expert")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("¿Qué es un bean?"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("¿Qué es un bean?"))
                .andExpect(jsonPath("$.reply").value("Un objeto gestionado por Spring."));
    }

    @Test
    void expertConPreguntaVaciaResponde400() throws Exception {
        mockMvc.perform(post("/api/chat/expert")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("  "))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(chatService);
    }

    @Test
    void generateCodeDevuelveElCodigoComoApplicationJson() throws Exception {
        when(chatService.generateCode(new Requirement("Crea un record Product")))
                .thenReturn(new CodeDto("record Product(Long id) {} // año"));

        mockMvc.perform(post("/api/chat/code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"requirement": "Crea un record Product"}
                                """))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$.code").value("record Product(Long id) {} // año"));
    }

    @Test
    void generateCodeSinRequerimientoResponde400ConElErrorDelCampo() throws Exception {
        mockMvc.perform(post("/api/chat/code")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"requirement": " "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.requirement").value("El requerimiento es obligatorio"));
        verifyNoInteractions(chatService);
    }

    @Test
    void explainCodeRecibeTextoPlanoYDevuelveLaExplicacionEnJson() throws Exception {
        String code = "int x = 1;\nx++;";
        when(chatService.explainCode(code)).thenReturn(new CodeExplanationDto("Java", "Spring Boot", "Incrementa un número.",
                List.of(new LineExplanationDto(1, "Declara x."), new LineExplanationDto(2, "Suma uno.")),
                "x termina valiendo 2."));

        mockMvc.perform(post("/api/chat/explain")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(code))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.language").value("Java"))
                .andExpect(jsonPath("$.framework").value("Spring Boot"))
                .andExpect(jsonPath("$.summary").value("Incrementa un número."))
                .andExpect(jsonPath("$.lineByLine.length()").value(2))
                .andExpect(jsonPath("$.lineByLine[1].line").value(2))
                .andExpect(jsonPath("$.lineByLine[1].explanation").value("Suma uno."))
                .andExpect(jsonPath("$.finalExplanation").value("x termina valiendo 2."));
    }

    @Test
    void explainCodeConCodigoVacioResponde400() throws Exception {
        mockMvc.perform(post("/api/chat/explain")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("  "))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(chatService);
    }
}
