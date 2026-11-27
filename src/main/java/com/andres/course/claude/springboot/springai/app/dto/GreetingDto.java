package com.andres.course.claude.springboot.springai.app.dto;

/**
 * Respuesta del saludo: el nombre recibido y el saludo generado por el modelo.
 */
public record GreetingDto(String name, String reply) {
}
