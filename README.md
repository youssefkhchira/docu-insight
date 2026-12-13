# DocuInsight — Document Intelligence Demo

A full-stack portfolio project that accepts document images, runs an OCR + AI analysis pipeline, streams progress over WebSockets, and stores results in PostgreSQL. It supports a **fully local mock mode** (the default) and optional Google Cloud Vision + Gemini adapters.

## Stack
- Java 21, Spring Boot 4.2, Spring MVC, Validation, WebSocket/STOMP, Spring Data JPA
- Angular 22, TypeScript, RxJS, STOMP.js
- PostgreSQL 16 + Flyway
- Optional Google Cloud Vision OCR and Gemini Developer API

## Run without API keys (default)
The default providers are `mock` and require no Google credentials or external AI/OCR calls. Mock mode generates deterministic sample OCR text and a sample analysis. **It does not actually read the pixels in the uploaded image or run a real AI model.** This mode exists so the complete application flow can be demonstrated locally.

### Requirements
- Java 21+
- Maven 3.9+
- Node.js 22+ and npm
- Docker + Docker Compose (or a local PostgreSQL 16 instance)

### 1. Start PostgreSQL
From the project root:
```bash
docker compose up -d postgres
```

### 2. Start Spring Boot
```bash
cd backend
mvn spring-boot:run
```
No `.env` file or API keys are needed in mock mode. Backend: http://localhost:8080; health: http://localhost:8080/actuator/health.

### 3. Start Angular
In another terminal:
```bash
cd frontend
npm install
npm start
```
Open http://localhost:4200. Upload a PNG, JPEG, or WebP image (maximum 8 MB). The mock pipeline returns sample data, persists it, and sends job updates through `/topic/jobs/{jobId}`.

## Provider modes
The OCR and AI adapters are selected independently through Spring configuration.

| OCR_PROVIDER | AI_PROVIDER | Behavior | Keys required |
|---|---|---|---|
| `mock` (default) | `mock` (default) | Local deterministic demo | None |
| `google` | `mock` | Real Cloud Vision OCR + demo AI | Cloud Vision key |
| `mock` | `gemini` | Demo OCR + real Gemini analysis | Gemini key |
| `google` | `gemini` | Real OCR + real AI | Both keys |

Set environment variables before starting the backend. For example, to enable both Google services:
```bash
export OCR_PROVIDER=google
export AI_PROVIDER=gemini
export GOOGLE_VISION_API_KEY='your-vision-key'
export GEMINI_API_KEY='your-gemini-key'
mvn spring-boot:run
```
Gemini model defaults to `gemini-2.5-flash`; override with `GEMINI_MODEL`. Keep keys on the backend and never commit them. Google quotas, eligibility and billing terms can change; check the official pricing pages before use.

## API
- `POST /api/v1/documents/{jobId}` — multipart field `file`
- `GET /api/v1/documents` — latest processed documents
- `GET /api/v1/documents/{id}` — retrieve a result
- WebSocket handshake `/ws`; subscribe to `/topic/jobs/{jobId}`

## Architecture
- `application`: document-processing use case and orchestration
- `domain`: analysis and job update records
- `integration`: provider interfaces (`OcrService`, `AiAnalysisService`)
- `integration/mock`: deterministic local adapters
- `integration/google`: Google Vision and Gemini adapters
- `infrastructure/persistence`: JPA entities and repository
- `api`: REST endpoints and error handling

Provider implementations are selected with Spring Boot `@ConditionalOnProperty`; controllers and the processing use case depend only on interfaces.

## Limitations and security
- The demo has no authentication; do not expose it publicly with private documents.
- Images are processed in memory; OCR text and analysis results are persisted.
- Mock output is synthetic demonstration data, not a real OCR or AI result.
- Google mode sends document content to Google services; review their terms and avoid sending sensitive documents without appropriate safeguards.
- Validate upload types, file size, API quotas and provider configuration before deployment.

## Official documentation
- [Google Gemini API pricing](https://ai.google.dev/gemini-api/docs/pricing)
- [Google Cloud Vision pricing](https://cloud.google.com/vision/pricing)
- [Spring Boot documentation](https://docs.spring.io/spring-boot/reference/)
- [Angular documentation](https://angular.dev/)
