package com.andres.course.claude.springboot.springai.app.dto;

import java.util.List;

/** Explicación de un código generada por el modelo: resumen, detalle línea por línea y conclusión. */
public record CodeExplanationDto(
        String language,
        String summary,
        List<LineExplanationDto> lineByLine,
        String finalExplanation
) {
}
