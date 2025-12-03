# Orbis Demo - Holiday API with Voice AI

A Spring Boot application that provides a holiday checking API integrated with Home Assistant for voice queries via Google Nest Mini.

## Quick Start

### Prerequisites
- Docker & Docker Compose
- Google Nest Mini (for voice features)

### Running the Stack

```bash
# Clone and start
docker compose up -d

# Access Home Assistant
open http://localhost:8123

# Test the API
curl "http://localhost:8080/api/holidays/check?country=NL&date=2024-12-25&scope=national"
```

## API Endpoints

### Check Holiday

```
GET /api/holidays/check
```

**Parameters:**
| Parameter | Type   | Required | Description                                                |
| --------- | ------ | -------- | ---------------------------------------------------------- |
| country   | string | Yes      | ISO 3166-1 alpha-2 country code (e.g., NL, US, DE)         |
| date      | string | Yes      | Date in ISO format (YYYY-MM-DD)                            |
| scope     | string | No       | Holiday scope: national, regional, all (default: national) |

**Response (200 OK):**
```json
{
  "isHoliday": true,
  "holidayName": "Christmas Day",
  "date": "2024-12-25",
  "country": "NL"
}
```

**Error Response (400 Bad Request):**
```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid country code: XX",
  "path": "/api/holidays/check"
}
```

### Health Check

```
GET /api/holidays/health
```

**Response (200 OK):**
```json
{
  "status": "UP",
  "timestamp": "2024-01-15T10:30:00Z",
  "version": "1.0.0"
}
```

## Voice Commands

Once Home Assistant is configured with Google Assistant, you can ask:

- "Hey Google, is today a holiday?"
- "Hey Google, what holiday is today?"
- "Hey Google, am I off work today?"

## Architecture

```
┌──────────────────────┐     ┌─────────────────────┐
│   Google Nest Mini   │────▶│   Home Assistant    │
│    (Voice Input)     │     │    (Automation)     │
└──────────────────────┘     └──────────┬──────────┘
                                        │ REST
                                        ▼
                             ┌─────────────────────┐
                             │   Demo API (Java)   │
                             │   /api/holidays/*   │
                             └──────────┬──────────┘
                                        │ OAuth2
                                        ▼
                             ┌─────────────────────┐
                             │   Orbis Holiday API │
                             └─────────────────────┘
```

## Docker

### Build Locally

```bash
docker build -t demo:latest .
```

### Environment Variables

| Variable                   | Description                         |
| -------------------------- | ----------------------------------- |
| `SPRING_PROFILES_ACTIVE`   | Set to `docker` in containers       |
| `DEMO_SERVICE_URL`         | Backend API URL                     |
| `ENTRA_CLIENT_ID`          | OAuth2 Entra client ID              |
| `ENTRA_CLIENT_SECRET`      | OAuth2 Entra client secret          |
| `ORBIS_API_CLIENT_ID`      | Orbis API client ID                 |

## Development

```bash
# Run locally
./mvnw spring-boot:run

# Run tests
./mvnw test

# Build JAR
./mvnw clean package
```

## Project Structure

```
src/main/java/orbis/demo/
├── api/                    # REST API components
│   ├── HolidayApiController.java
│   ├── HolidayCheckResponse.java
│   ├── HealthResponse.java
│   ├── ErrorResponse.java
│   └── GlobalExceptionHandler.java
├── service/
│   └── HolidayService.java
├── config/
│   └── SecurityConfig.java
└── DemoApplication.java
```

## License

Proprietary - Orbis
