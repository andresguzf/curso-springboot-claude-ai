package com.andres.course.claude.springboot.springai.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Requerimiento a partir del cual el modelo genera código Java. */
public record Requirement(

        @NotBlank(message = "El requerimiento es obligatorio")
        @Size(max = 2000, message = "El requerimiento no puede superar los {max} caracteres")
        String requirement
) {
}
