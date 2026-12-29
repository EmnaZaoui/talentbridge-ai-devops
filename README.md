<p align="center">
<img src="talentbridge-web/public/logo.webp" alt="TalentBridge AI" width="420">
</p>

<p align="center">
  An intelligent, multi-company recruitment management platform built on a microservices architecture.
</p>

## Table of contents

- [Overview](#overview)
- [Features](#features)
- [Architecture](#architecture)
- [Technologies used](#technologies-used)
- [Prerequisites](#prerequisites)
- [Getting started](#getting-started)
- [Configuration](#configuration)
- [Demo accounts](#demo-accounts)
- [API documentation](#api-documentation)
- [Testing](#testing)
- [Troubleshooting](#troubleshooting)
- [Known limitations](#known-limitations)

## Overview

TalentBridge AI connects companies and recruiters with candidates. Companies publish job offers and manage
their recruitment pipeline. Candidates build a profile, upload their CV and apply to offers. Local AI models
extract CV information and assist recruiters, while matching scores are computed by deterministic Java logic.
Hiring decisions always remain with people.

## Features

**Candidates**
- Profile with skills, experience, education, certifications and projects
- PDF and DOCX CV management
- Offer search, filtering and application submission
- Application tracking and interview schedule

**Recruiters**
- Company workspace and colleague accounts
- Job offers: draft, publish, archive and restore
- Configurable matching criteria and weights
- Application pipeline, internal comments and interviews
- Explainable candidate ranking, comparison and talent pool
- AI assistant, job description and interview question generation
- Recruitment dashboard

**Administrators**
- User account supervision and company overview

**Security**
- Stateless JWT authentication with BCrypt password hashing
- Role-based access control (`ADMIN`, `RECRUITER`, `CANDIDATE`)
- Company-level data isolation enforced by the backend

## Architecture

```mermaid
flowchart LR
    UI[Angular :4200] --> GW[Gateway :8080]
    GW --> AUTH[auth-service :8081]
    GW --> JOB[job-service :8082]
    GW --> REC[recruitment-service :8083]
    GW --> AI[agent-service :8084]
    AUTH -->|Feign| JOB
    REC -->|Feign| JOB
    AI -->|Feign| JOB
    AI -->|Feign| REC
    AI --> OLLAMA[Ollama]
    AUTH --> A[(auth_db)]
    JOB --> J[(job_db)]
    REC --> R[(recruitment_db)]
    AI --> V[(ai_db + pgvector)]
```

All services register with `discovery-service` (Eureka, port 8761).

| Module | Responsibility |
|---|---|
| `discovery-service` | Service registry |
| `gateway-service` | Single entry point, routing and CORS |
| `auth-service` | Accounts, roles, JWT and recruiter association |
| `job-service` | Companies, job offers and matching criteria |
| `recruitment-service` | Candidates, CVs, applications and interviews |
| `agent-service` | CV analysis, matching and AI assistant |
| `security-common` | Shared security library (not a microservice) |
| `talentbridge-web` | Angular web application |

## Technologies used

- **Language & Framework:** Java 21, Spring Boot 4
- **Cloud & Microservices:** Spring Cloud (Eureka, Gateway, OpenFeign), Resilience4j
- **Security:** Spring Security, JWT (JJWT)
- **Persistence:** Spring Data JPA, PostgreSQL, pgvector
- **AI & Document Processing:** Spring AI, Ollama (`llama3.1:8b`, `nomic-embed-text`), Apache Tika
- **API Documentation:** Swagger / OpenAPI (springdoc-openapi)
- **Frontend:** Angular 20+, TypeScript, HTML, CSS
- **Build & Tooling:** Maven, JUnit, Mockito

## Prerequisites

| Tool | Version |
|---|---|
| Git | Any recent version |
| JDK | 21 |
| Maven | 3.9 or later (or the one bundled with IntelliJ IDEA) |
| Node.js | A LTS release supported by the project's Angular version |
| PostgreSQL | With the pgvector extension |
| Ollama | Recent version |

At least 16 GB of RAM is recommended to run all services and the language model.

## Getting started

### 1. Clone the repository

```bash
git clone https://github.com/<your-username>/talentbridge-ai.git
cd talentbridge-ai
```

### 2. Install pgvector

**Windows:** install Visual Studio Build Tools with "Desktop development with C++", then run the following in
*x64 Native Tools Command Prompt* as administrator. Adjust the PostgreSQL version in the path.

```bat
set "PGROOT=C:\Program Files\PostgreSQL\18"
cd %TEMP%
git clone --branch v1.0.0 https://github.com/pgvector/pgvector.git
cd pgvector
nmake /F Makefile.win
nmake /F Makefile.win install
```

**Ubuntu / Debian:**

```bash
sudo apt install postgresql-18-pgvector
```

### 3. Create the databases

Run each statement separately in `psql` or pgAdmin:

```sql
CREATE DATABASE auth_db;
CREATE DATABASE job_db;
CREATE DATABASE recruitment_db;
CREATE DATABASE ai_db;
```

Tables, the `vector` extension and demo data are created at startup. The database user must be allowed to
create extensions. Demo data expects empty databases.

### 4. Download the AI models

```bash
ollama pull llama3.1:8b
ollama pull nomic-embed-text
```

Make sure Ollama is running on `http://localhost:11434`.

> ⚠️ `nomic-embed-text` produces 768-dimensional vectors. The `cv_embedding` table is created with `vector(768)`.

### 5. Set the environment variables

Linux / macOS:

```bash
export DB_PASSWORD=your_postgres_password
export JWT_SECRET=a-long-random-secret-of-at-least-32-characters
export OLLAMA_MODEL=llama3.1:8b
```

Windows PowerShell:

```powershell
$env:DB_PASSWORD="your_postgres_password"
$env:JWT_SECRET="a-long-random-secret-of-at-least-32-characters"
$env:OLLAMA_MODEL="llama3.1:8b"
```

Set them in every terminal that starts a service, or in the IntelliJ run configurations.
`JWT_SECRET` must be identical for all services.

### 6. Build the backend

```bash
mvn clean install
```

### 7. Start the services

Start each command in its own terminal, in this order. Wait for `discovery-service` before starting the others.

```bash
mvn -pl discovery-service spring-boot:run
mvn -pl auth-service spring-boot:run
mvn -pl job-service spring-boot:run
mvn -pl recruitment-service spring-boot:run
mvn -pl agent-service spring-boot:run
mvn -pl gateway-service spring-boot:run
```

Open `http://localhost:8761` and check that the five client services are registered.
In IntelliJ IDEA, you can instead open the root `pom.xml` and run each `*Application` class.

### 8. Start the frontend

```bash
cd talentbridge-web
npm install
npx ng serve --proxy-config proxy.conf.json
```

Open `http://localhost:4200`.

## Configuration

| Variable | Default | Description |
|---|---|---|
| `DB_HOST` | `localhost` | PostgreSQL host (port 5432) |
| `DB_USERNAME` | `postgres` | Database user |
| `DB_PASSWORD` | `postgres` | Database password |
| `JWT_SECRET` | Development value | Token signing key; always override it outside local development |
| `EUREKA_URL` | `http://localhost:8761/eureka` | Service registry |
| `FRONTEND_URL` | `http://localhost:4200` | Allowed CORS origin |
| `OLLAMA_URL` | `http://localhost:11434` | Ollama endpoint |
| `OLLAMA_MODEL` | `llama3.1:8b` | Chat model |

## Demo accounts

For local development only.

| Role | Email | Password |
|---|---|---|
| Administrator | `admin@talentbridge.com` | `Admin123!` |
| Recruiter | `recruiter@technova.com` | `Recruit123!` |
| Candidate | `candidate@mail.com` | `Candidat123!` |

**Suggested walkthrough:** sign in as the candidate, upload a CV and apply to the demo offer. Then sign in as
the recruiter, open *Matching IA*, run the analysis and ask the assistant about the applicants.

## API documentation

Swagger UI is available on each business service:

| Service | URL |
|---|---|
| Auth | `http://localhost:8081/swagger-ui.html` |
| Job | `http://localhost:8082/swagger-ui.html` |
| Recruitment | `http://localhost:8083/swagger-ui.html` |
| AI | `http://localhost:8084/swagger-ui.html` |

Call `POST /api/auth/login`, then paste the token in **Authorize**.

| Gateway prefix | Service |
|---|---|
| `/api/auth`, `/api/users` | auth-service |
| `/api/jobs` | job-service |
| `/api/recruitment` | recruitment-service |
| `/api/ai` | agent-service |

## Testing

```bash
mvn test
```

## Troubleshooting

| Problem | Solution |
|---|---|
| `503` from the gateway | Wait up to a minute for service discovery, then check Eureka |
| `password authentication failed` | Check `DB_PASSWORD` in that terminal or run configuration |
| `extension "vector" is not available` | Install pgvector for the PostgreSQL version in use |
| `model not found` | Run `ollama pull` for the configured models |
| `401` on every request | Use the same `JWT_SECRET` everywhere, then sign in again |
| CV analysis is slow | Expected on CPU; the first analysis takes the longest |
| CV rejected as unreadable | Scanned image PDFs are not supported (no OCR) |

## Known limitations

- Assistant conversation memory is kept in RAM and is lost on restart.
- A disabled account keeps access to other services until its token expires (24 hours).
- CV files are stored on the local disk of `recruitment-service`.
- AI output can be inaccurate and must be reviewed by a recruiter.
- Containerization and CI/CD are planned for the DevOps phase.