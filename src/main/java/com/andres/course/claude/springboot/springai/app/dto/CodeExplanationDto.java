package com.andres.course.claude.springboot.springai.app.dto;

import org.jspecify.annotations.Nullable;

import java.util.List;

/** Explicación de un código generada por el modelo: resumen, detalle línea por línea y conclusión. {@code framework} es null si no aplica. */
public record CodeExplanationDto(
        String language,
        @Nullable String framework,
        String summary,
        List<LineExplanationDto> lineByLine,
        String finalExplanation
) {
}
