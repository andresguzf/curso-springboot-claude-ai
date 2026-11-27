# CLAUDE.md

Guía para Claude Code en este proyecto. Responde y comenta el código en español; los nombres técnicos van en inglés.

## Qué es

API REST de chat con **Spring AI** sobre un modelo local de **Ollama** (`qwen3:4b` por defecto). Es el proyecto 6 del curso de Spring Boot con Claude Code.

## Stack

- Java 25, Spring Boot 4.1.3, Maven (wrapper `./mvnw`), empaquetado jar
- Spring AI 2.0.3 (`spring-ai-starter-model-ollama`, versión gestionada por `spring-ai-bom`)
- Spring Web MVC, Bean Validation, Actuator, springdoc-openapi (Swagger UI), DevTools
- Configuración en `src/main/resources/application.properties`. Sin base de datos por ahora.

## Arquitectura

Paquete base: `com.andres.course.claude.springboot.springai.app`

| Capa | Contenido |
|------|-----------|
| `controllers` | `ChatController`: `POST /api/chat` |
| `services` | `ChatService` (interface) + `ChatServiceImpl`, que usa el `ChatModel` autoconfigurado |
| `dto` | `ChatDto` (record): `message` (obligatorio, máx. 2000) y `reply` (solo lectura, lo llena el modelo) |
| `exceptions` | `GlobalExceptionHandler`: `ProblemDetail`; 400 con errores por campo y 503 si Ollama no responde |
| `models`, `repositories` | Vacíos (solo `package-info.java`), reservados para cuando se agregue JPA |

Sigue la skill `spring-boot-best-practices` (en `.claude/skills/`): capas controllers / services (interface + impl) / repositories / models, DTOs como `record`, inyección por constructor.

## Comandos

```bash
ollama serve               # en otra terminal
ollama pull qwen3:4b
./mvnw spring-boot:run     # http://localhost:8080
./mvnw test
```

Swagger UI: `http://localhost:8080/swagger-ui.html` · Health: `/actuator/health`

## Configuración

- `OLLAMA_BASE_URL` (por defecto `http://localhost:11434`) y `OLLAMA_CHAT_MODEL` (por defecto `qwen3:4b`). Plantilla en `.env.example`.
- Reintentos de Spring AI limitados a 3 con backoff corto, para responder 503 rápido si Ollama no corre.

## Reglas

- Nunca subas secretos: `.env`, `.mcp.json` y `.claude/settings.local.json` están en `.gitignore`. Usa variables de entorno con valor por defecto en `application.properties`.
- El MCP de GitHub está configurado en scope local (fuera del repo).
- Cada cambio de comportamiento lleva su test (`ChatControllerTest` con `@WebMvcTest`, `ChatServiceImplTest` con el `ChatModel` mockeado).
