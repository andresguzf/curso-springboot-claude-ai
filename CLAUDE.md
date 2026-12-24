# CLAUDE.md

Guía para Claude Code en este proyecto. Responde y comenta el código en español; los nombres técnicos van en inglés.

## Qué es

API REST de chat con **Spring AI** sobre un modelo local de **Ollama** (`qwen3.5:4b` por defecto). Es el proyecto 6 del curso de Spring Boot con Claude Code.

## Stack

- Java 25, Spring Boot 4.1.3, Maven (wrapper `./mvnw`), empaquetado jar
- Spring AI 2.0.3 (`spring-ai-starter-model-ollama`, versión gestionada por `spring-ai-bom`)
- Spring Web MVC, Bean Validation, Actuator, springdoc-openapi (Swagger UI), DevTools
- Configuración en `src/main/resources/application.properties`. Sin base de datos por ahora.

## Arquitectura

Paquete base: `com.andres.course.claude.springboot.springai.app`

| Capa | Contenido |
|------|-----------|
| `controllers` | `ChatController`: `POST /api/chat` y `GET /api/chat/greeting?name=` y `POST /api/chat/expert` (body `text/plain`) y `POST /api/chat/code` y `POST /api/chat/explain` (body `text/plain`) |
| `services` | `ChatService` (interface) + `ChatServiceImpl`, que usa un `ChatClient` construido con el `ChatClient.Builder` autoconfigurado. `greeting(name)` usa system prompt (alemán en 5 líneas + traducción al español, sin MD) y user prompt con plantilla `{name}`. `expert(question)` usa system prompt de experto en Java, Spring Boot y microservicios. `generateCode(requirement)` genera código solo de Java / Spring Boot. `explainCode(code)` explica un código en español, línea por línea |
| `dto` | `Requirement` (record: `requirement`, obligatorio, máx. 2000) → `CodeDto` (record: `code`) · `CodeExplanationDto` (record: `language`, `framework` (null si no aplica), `summary`, `lineByLine`: lista de `LineExplanationDto(line, explanation)`, `finalExplanation`) · `GreetingDto` (record: `name`, `reply`) · `ChatDto` (record): `message` (obligatorio, máx. 2000) y `reply` (solo lectura, lo llena el modelo) |
| `exceptions` | `GlobalExceptionHandler`: `ProblemDetail`; 400 con errores por campo y 503 si Ollama no responde |
| `models`, `repositories` | Vacíos (solo `package-info.java`), reservados para cuando se agregue JPA |

## Available skills

| Skill | Ubicación | Propósito |
|---|---|---|
| `spring-boot-best-practices` | `.claude/skills/spring-boot-best-practices/` | Crea proyectos Spring Boot con Spring Initializr (Java 25, Spring Boot 4.1.2+, Maven, jar, `application.properties`) y mantiene la arquitectura controllers / services (interface + impl) / repositories / models, con DTOs `record`, Mapper explícito, excepciones con `ProblemDetail`, JPA + PostgreSQL bajo demanda y vistas Thymeleaf + Tailwind. |

La skill es un **symlink** al original en `../2-spring-di/.claude/skills/spring-boot-best-practices/` (ruta relativa, igual que en `3-spring-api` y `5-mcp`). Editar sus archivos desde aquí modifica el original de `2-spring-di`. En un clon aislado de este repositorio el symlink queda roto: la skill vive en el repositorio del proyecto `2-spring-di`.

## Skill trigger rules

Usa `spring-boot-best-practices` cuando el usuario:

- Pida crear, agregar o modificar un controller, service, DTO, mapper, model, entity o repository de Spring (p. ej. un endpoint nuevo junto a `ChatController`).
- Pida agregar endpoints REST a la API o cambiar los existentes (`/api/chat`).
- Pida cambiar el manejo de errores (`GlobalExceptionHandler`, `ProblemDetail`) o las validaciones de un DTO.
- Pida agregar persistencia: Spring Data JPA, Hibernate, PostgreSQL o base de datos, un `CrudRepository` / `JpaRepository` o una entity `@Entity` (por ejemplo, guardar el historial de conversaciones).
- Pida crear un proyecto Spring Boot nuevo.

Reglas clave de la skill en este proyecto:

- El proyecto **ya existe**: no vuelvas a ejecutar el script de Initializr; respeta el package base.
- **No hay** JPA ni base de datos: se agregan solo cuando se pide persistencia; `models` y `repositories` están reservados para eso.
- La lógica de IA (`ChatModel` / `ChatClient` de Spring AI) va en los services, nunca en el controller.
- Inyección por constructor con campos `final`; DTOs como `record` con Bean Validation.
- Para ejecutar la aplicación localmente usa siempre: `./mvnw -DskipTests spring-boot:run`.

## Comandos

```bash
ollama serve               # en otra terminal
ollama pull qwen3.5:4b
./mvnw spring-boot:run     # http://localhost:8080
./mvnw test
```

Swagger UI: `http://localhost:8080/swagger-ui.html` · Health: `/actuator/health`

## Configuración

- `OLLAMA_BASE_URL` (por defecto `http://localhost:11434`) y `OLLAMA_CHAT_MODEL` (por defecto `qwen3.5:4b`). Plantilla en `.env.example`.
- Thinking activado (por defecto del modelo): más lento, pero razona antes de contestar; Spring AI lo separa y `content` trae solo la respuesta. Para respuestas rápidas con `qwen3.5:4b` se puede usar `spring.ai.ollama.chat.think=false`; con `qwen3:4b` no, porque mezcla el razonamiento con la respuesta.
- Reintentos de Spring AI limitados a 3 con backoff corto, para responder 503 rápido si Ollama no corre.

## Reglas

- Nunca subas secretos: `.env`, `.mcp.json` y `.claude/settings.local.json` están en `.gitignore`. Usa variables de entorno con valor por defecto en `application.properties`.
- El MCP de GitHub está configurado en scope local (fuera del repo).
- Cada cambio de comportamiento lleva su test (`ChatControllerTest` con `@WebMvcTest`, `ChatServiceImplTest` con un `ChatClient` real sobre el `ChatModel` mockeado).
