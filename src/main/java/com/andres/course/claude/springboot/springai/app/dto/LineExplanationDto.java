package com.andres.course.claude.springboot.springai.app.dto;

/** Explicación de una línea de código: su número (desde 1) y lo que hace. */
public record LineExplanationDto(int line, String explanation) {
}
