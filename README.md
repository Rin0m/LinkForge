# LinkForge

[![CI](https://github.com/Rin0m/LinkForge/actions/workflows/ci.yml/badge.svg)](https://github.com/Rin0m/LinkForge/actions/workflows/ci.yml)

A clean, production-style **URL Shortener REST API** built with **Java 21** and **Spring Boot**.

## Features

- Shorten long URLs into unique 6-character Base62 codes
- HTTP `302` redirection with automatic click tracking
- Bean Validation (`@Valid`) for URL format & length
- Centralized JSON error handling (`@RestControllerAdvice`)
- Interactive OpenAPI / Swagger UI documentation
- Integration tests with JUnit & `MockMvc`
- Multi-stage `Dockerfile` and automated GitHub Actions CI pipeline

## Tech Stack

- **Java 21**, **Spring Boot 4** (Web MVC, Data JPA, Validation)
- **H2** In-Memory Database
- **Springdoc OpenAPI / Swagger UI**
- **JUnit** & **MockMvc**
- **Maven**, **Docker**, **GitHub Actions**

## Quick Start

### Run locally
```bash
./mvnw spring-boot:run
```

### Run tests
```bash
./mvnw test
```

### Run with Docker
```bash
docker build -t linkforge .
docker run -p 8080:8080 linkforge
```

Once running, open the interactive Swagger UI at:
`http://localhost:8080/swagger-ui/index.html`

## API Endpoints

| Method | Endpoint | Description | Status |
|---|---|---|---|
| `POST` | `/api/urls` | Create a new short URL | `201 Created` |
| `GET` | `/{shortCode}` | Redirect to the original URL & increment click count | `302 Found` |
| `GET` | `/api/urls/{shortCode}` | Get metadata & click statistics | `200 OK` |

### Example Request

```bash
curl -X POST http://localhost:8080/api/urls \
  -H "Content-Type: application/json" \
  -d '{"originalUrl": "https://github.com/Rin0m/LinkForge"}'
```

### Example Response (`201 Created`)

```json
{
  "shortCode": "XZYewZ",
  "shortUrl": "http://localhost:8080/XZYewZ",
  "originalUrl": "https://github.com/Rin0m/LinkForge",
  "createdAt": "2026-12-26T23:07:10.608567",
  "clickCount": 0
}
```

## Project Structure

```text
src/main/java/com/github/rin0m/linkforge
├── controller   # REST endpoints
├── dto          # Request/Response Java records
├── exception    # Custom exceptions & GlobalExceptionHandler
├── model        # JPA entities
├── repository   # Spring Data JPA repositories
└── service      # Business logic & Base62 code generation
```