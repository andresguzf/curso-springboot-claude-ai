package com.andres.course.claude.springboot.springai.app.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Mismo record para request y response: el cliente envía {@code message} y la API
 * devuelve el mismo mensaje junto con la respuesta del modelo en {@code reply}.
 */
public record ChatDto(

        @NotBlank(message = "El mensaje es obligatorio")
        @Size(max = 2000, message = "El mensaje no puede superar los {max} caracteres")
        String message,

        // Lo genera el modelo: se ignora en el request.
        @JsonProperty(access = JsonProperty.Access.READ_ONLY)
        String reply
) {
}
