# Curso Spring Boot + Claude Code: Spring AI

API REST de chat construida con **Spring Boot 4** y **Spring AI**, conectada a un modelo de lenguaje que corre en local con **Ollama**. Es parte del curso de Spring Boot con Claude Code.

## Tecnologías

- Java 25
- Spring Boot 4.1.3 (Web MVC, Validation, Actuator, DevTools)
- Spring AI 2.0.3 con Ollama
- springdoc-openapi (Swagger UI)
- Maven

## Requisitos

- JDK 25
- [Ollama](https://ollama.com) instalado

## Puesta en marcha

1. Levanta Ollama y descarga el modelo:

   ```bash
   ollama serve
   ollama pull qwen3.5:4b
   ```

2. (Opcional) Copia la plantilla de variables de entorno y ajústala:

   ```bash
   cp .env.example .env
   ```

3. Ejecuta la aplicación:

   ```bash
   ./mvnw spring-boot:run
   ```

La API queda en `http://localhost:8080`.

## Endpoints

### `POST /api/chat`

Request:

```json
{ "message": "¿Qué es Spring AI?" }
```

Response `200`:

```json
{ "message": "¿Qué es Spring AI?", "reply": "Spring AI es ..." }
```

### `GET /api/chat/greeting?name={nombre}`

Pide al modelo un "hola mundo" con el nombre indicado. El system prompt pide la respuesta en alemán (5 líneas) y debajo su traducción al español, sin Markdown.

Response `200`:

```json
{ "name": "Andrés", "reply": "Bonjour le monde, Andrés !" }
```

`name` es obligatorio (máx. 50 caracteres); si falta o está vacío responde `400`.

### `POST /api/chat/expert`

Experto en Java, Spring Boot y microservicios. La pregunta se envía como texto plano en el body (máx. 2000 caracteres):

```bash
curl -X POST http://localhost:8080/api/chat/expert -H "Content-Type: text/plain" -d '¿Qué es un bean de Spring?'
```

Response `200`:

```json
{ "message": "¿Qué es un bean de Spring?", "reply": "Un bean es ..." }
```

### `POST /api/chat/code`

Genera código Java / Spring Boot a partir de un requerimiento (máx. 2000 caracteres).

Request:

```json
{ "requirement": "Crea un record Product con id, name y price" }
```

Response `200`:

```json
{ "code": "public record Product(...) { }" }
```

### `POST /api/chat/explain`

Explica un código en español, línea por línea. El código va como texto plano en el body (máx. 2000 caracteres).

```bash
curl -X POST http://localhost:8080/api/chat/explain -H "Content-Type: text/plain" --data-binary $'int x = 1;\nx++;'
```

Response `200`:

```json
{
  "language": "Java",
  "framework": null,
  "summary": "...",
  "lineByLine": [
    { "line": 1, "explanation": "..." }
  ],
  "finalExplanation": "..."
}
```

### Errores

Formato `ProblemDetail` (RFC 9457):

- `400`: mensaje vacío o de más de 2000 caracteres, con el detalle por campo en `errors`.
- `503`: no se pudo conectar con Ollama.

Prueba rápida:

```bash
curl -X POST http://localhost:8080/api/chat -H "Content-Type: application/json" -d '{"message":"Hola"}'
```

## Documentación y monitoreo

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI: `http://localhost:8080/v3/api-docs`
- Health: `http://localhost:8080/actuator/health`

## Configuración

| Variable | Por defecto | Descripción |
|----------|-------------|-------------|
| `OLLAMA_BASE_URL` | `http://localhost:11434` | URL del servidor Ollama |
| `OLLAMA_CHAT_MODEL` | `qwen3.5:4b` | Modelo de chat |

## Estructura

```
src/main/java/com/andres/course/claude/springboot/springai/app
├── controllers   # ChatController
├── services      # ChatService + ChatServiceImpl (usa ChatClient de Spring AI)
├── dto           # ChatDto, GreetingDto, Requirement, CodeDto, CodeExplanationDto, LineExplanationDto (records)
├── exceptions    # GlobalExceptionHandler (ProblemDetail)
├── models        # reservado
└── repositories  # reservado
```

## Tests

```bash
./mvnw test
```

## Autor

Andrés Guzmán
