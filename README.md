# HealthAssist AI
[![Java CI](https://github.com/asbuet/healthassist-ai/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/asbuet/healthassist-ai/actions/workflows/ci.yml)

[![Live AI Evaluation](https://github.com/asbuet/healthassist-ai/actions/workflows/ai-evaluation.yml/badge.svg?branch=master)](https://github.com/asbuet/healthassist-ai/actions/workflows/ai-evaluation.yml)

An enterprise-oriented AI health insurance assistant built with
Java 21, Spring Boot, Spring AI, OpenAI, PostgreSQL and pgvector.

HealthAssist AI demonstrates practical integration of generative AI,
retrieval-augmented generation (RAG), conversational memory,
business tool calling, Model Context Protocol (MCP), and controlled
agentic workflow orchestration.

## Project Objectives

- Demonstrate enterprise Java and LLM integration.
- Ground insurance information in synthetic policy documents.
- Execute deterministic business calculations.
- Provide persistent conversational memory.
- Expose reusable business functions through MCP.
- Implement controlled AI workflows and execution boundaries.
- Demonstrate automated AI evaluation and observability.

## Core Features

- OpenAI LLM integration
- External system prompt management
- Provider-native structured AI responses
- Text embeddings and semantic search
- Retrieval-Augmented Generation (RAG)
- Policy source citations
- Persistent PostgreSQL conversation memory
- Java business tool calling
- Multi-tool orchestration
- Authenticated MCP server
- LLM-based intent classification
- Controlled agentic workflow routing
- Policy-grounded reimbursement calculations
- JUnit and Mockito regression testing
- Automated live AI evaluation
- Spring Boot Actuator and Micrometer metrics
- Docker and Docker Compose deployment

## Technology Stack

| Component | Technology |
|-----------|------------|
| Language | Java 21 |
| Framework | Spring Boot 4.2.1 |
| AI Framework | Spring AI 2.1.1 |
| LLM | GPT-5.4-mini |
| Embeddings | text-embedding-3-small |
| Database | PostgreSQL 17 |
| Vector Database | pgvector |
| AI Protocol | MCP |
| Security | Spring Security |
| Testing | JUnit 5, Mockito, PowerShell |
| Monitoring | Actuator, Micrometer |
| Deployment | Docker, Docker Compose |
| Build | Maven |
| Version Control | Git |

## Architecture

```mermaid
flowchart TD
    Client[API and MCP Clients] --> Security[Spring Security]
    Security --> API[REST Controllers]
    Security --> MCP[MCP Server]
    API --> Agent[Agent Workflow Orchestrator]
    Agent --> Classifier[LLM Intent Classification]
    Agent --> General[General AI Service]
    Agent --> RAG[RAG Service]
    Agent --> Tools[Business Tool Service]
    Agent --> Combined[Combined Policy Calculation Workflow]
    API --> Memory[Conversational Memory]
    MCP --> Tools
    Tools --> Business[Java Business Logic]
    Combined --> Business
    Combined --> Vector[Policy Vector Retrieval]
    RAG --> Vector
    Vector --> DB[PostgreSQL and pgvector]
    Memory --> DB
    Classifier --> OpenAI[OpenAI API]
    General --> OpenAI
    RAG --> OpenAI
    Tools --> OpenAI
    Agent --> Metrics[Micrometer and Actuator]
```

## Prerequisites

- Java 21
- Docker Desktop with Docker Compose
- Git
- PowerShell
- OpenAI API key with appropriate permissions

## Local Deployment

Configure the following environment variables in the current
PowerShell session using secure input:

- OPENAI_API_KEY
- POSTGRES_PASSWORD
- MCP_DEV_PASSWORD

The MCP development password must contain at least 16 characters.

For a fresh installation, prepare the database volume and image:

```powershell
docker volume create healthassist-pgdata
docker pull pgvector/pgvector:pg17
```

Build the application:

```powershell
.\mvnw.cmd clean package "-DskipTests"
docker compose build app
```

Start the application:

```powershell
docker compose up -d
```

For subsequent startups:

```powershell
.\scripts\start-local.ps1
```

Stop the application:

```powershell
docker compose down
```

The external database volume preserves policy documents and
conversation data across container recreation.

## API Authentication

Protected endpoints require HTTP Basic authentication using:

- Username: mcp-dev
- Password: value of MCP_DEV_PASSWORD

API requests can be authenticated from PowerShell using a
securely entered password.

```powershell
$secret = Read-Host "Enter development password" -AsSecureString

$password = [System.Net.NetworkCredential]::new("", $secret).Password

$headers = @{
    Authorization = "Basic " + [Convert]::ToBase64String(
        [Text.Encoding]::UTF8.GetBytes("mcp-dev:$password")
    )
}

Remove-Variable secret,password
```

Never publish or commit authentication credentials.

## Initialize Synthetic Policy Data

On a fresh database, load the sample policies:

```powershell
Invoke-RestMethod `
    -Uri "http://127.0.0.1:8080/api/v1/policies/load-samples" `
    -Method Post `
    -Headers $headers
```

## API Endpoints

| Endpoint | Purpose |
|----------|---------|
| POST /api/v1/assistant/ask | General assistant |
| POST /api/v1/assistant/ask-structured | Structured AI response |
| POST /api/v1/assistant/ask-rag | Policy-grounded assistant |
| POST /api/v1/conversations/{id}/ask | Persistent conversations |
| POST /api/v1/tools/ask | AI business tool execution |
| POST /api/v1/policies/load-samples | Load synthetic policies |
| POST /api/v1/policies/search | Semantic policy search |
| POST /api/v1/agent/ask | Intelligent agent workflow |
| /mcp | Streamable HTTP MCP |
| GET /actuator/health | Application health |
| GET /actuator/info | Application information |
| GET /actuator/metrics | Operational metrics |

## Example Agent Request

```json
{
  "question": "Using sample policy HA-001, calculate my estimated physiotherapy reimbursement.",
  "calculationInput": {
    "policyId": "HA-001",
    "eligibleExpense": 200,
    "amountAlreadyReimbursed": 500
  }
}
```

Expected workflow:

1. Classify the user intent.
2. Retrieve synthetic policy HA-001.
3. Validate the annual limit and reimbursement percentage.
4. Calculate remaining annual benefit.
5. Calculate estimated reimbursement.
6. Calculate unreimbursed eligible expense.
7. Return the result with a policy citation.

Expected estimated reimbursement: CAD 100.00.

## Automated Testing

Execute the focused Java regression suite:

```powershell
.\mvnw.cmd "-Dtest=BenefitCalculationServiceTest,AgentWorkflowServiceTest,PolicyTermsServiceTest,PolicyCalculationWorkflowServiceTest" test
```

Execute the live AI evaluation suite:

```powershell
powershell.exe -NoProfile -File .\scripts\evaluate-agent.ps1
```

Live evaluations require a running application, initialized
sample policies and valid OpenAI credentials.

Evaluation reports are generated under:

target/ai-evaluation/

### Automated Test Coverage
| Category | Test Cases |
|----------|-----------:|
| Business logic | 16 |
| Agent routing | 7 |
| Policy terms validation | 5 |
| Combined workflow | 5 |
| RAG response validation | 5 |
| Live AI evaluation | 10 |
| Total | 48 |

Live AI testing involves nondeterministic model behaviour and
may produce different results across executions.

## Continuous Integration and AI Evaluation

HealthAssist AI uses two independent GitHub Actions workflows.

### Conventional CI

- Automated Java 21 and Maven builds.
- 38 deterministic regression tests.
- Automated regression quality gates.
- Downloadable test summary reports.
- Protected master branch and pull request validation.
- No OpenAI credentials required.

### Live AI Evaluation

- Manually triggered GitHub Actions workflow.
- Protected GitHub environment and manual approval.
- Environment-scoped OpenAI credentials.
- Dynamically generated database and MCP credentials.
- Temporary Docker infrastructure.
- Automated synthetic policy initialization.
- 10 live AI evaluation scenarios.
- AI evaluation quality gate and CSV reports.
- Automatic infrastructure cleanup.

### AI Reliability Improvement

Automated live evaluation identified a citation contract
violation for insufficient-information RAG responses.

The issue was resolved using deterministic Java response
validation and five additional regression tests.

The subsequent live evaluation achieved a 100% pass rate
across the 10 defined scenarios.

Live AI results may vary across execution runs.

## Security and Responsible AI

- Credentials are not embedded in source code or Docker images.
- API endpoints require authentication.
- Published container ports are bound to localhost.
- MCP requests are subject to Host and Origin restrictions.
- Financial calculations use validated BigDecimal arithmetic.
- Unsupported business actions are restricted.
- The agent endpoint enforces prompt length validation.
- Sensitive prompt and tool content logging is disabled.
- Only synthetic insurance policies are used.

## Observability

The application provides:

- Application health indicators
- JVM and database metrics
- AI model execution latency
- Token usage measurements
- Vector database operation metrics
- Custom workflow execution metrics
- Intent and workflow status tagging

## Limitations

HealthAssist AI is a personal learning and portfolio prototype,
not a production insurance system.

- Uses synthetic insurance policies only.
- Does not adjudicate or approve insurance claims.
- Combined policy calculations currently support HA-001.
- Conversational memory is exposed through a separate endpoint.
- The application uses local development authentication.
- Production authorization, rate limiting, TLS, secrets
  management and retention controls require further development.
- Live AI evaluations do not guarantee complete factual accuracy,
  hallucination prevention or prompt injection resistance.

## Advanced Hybrid RAG

HealthAssist AI combines semantic vector retrieval
with PostgreSQL full-text search.

Key capabilities:

- Configurable Top-K and similarity thresholds.
- Metadata-based policy filtering.
- Automatic policy-ID extraction.
- PostgreSQL full-text search with GIN indexing.
- Deterministic domain-specific keyword extraction.
- Reciprocal Rank Fusion (RRF).
- Document deduplication and deterministic ranking.
- Hybrid retrieval with grounding eligibility safeguards.
- Policy-grounded responses and citation validation.

The hybrid RAG workflow requires semantic support
before admitting documents into the LLM context.

This independent portfolio prototype uses exclusively
synthetic insurance policies.

## Quality Engineering

- 77 automated Java regression tests.
- 15 live AI evaluation scenarios.
- 44 supplementary advanced retrieval evaluation scenarios.
- GitHub Actions CI and live AI quality gates.
- Protected branch and pull request workflow.
- 
## Author

Anjan Sen

Senior Java Developer | Senior Systems Analyst |
QA Automation | Enterprise AI Integration

Independent professional development and portfolio project.

## Version

1.1.0