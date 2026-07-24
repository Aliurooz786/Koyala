# Koyala — High Level Design (HLD) Document

| Field | Value |
| --- | --- |
| **Project** | Koyala — Multi-Agent Communication & Decision Intelligence Platform |
| **Document Type** | High Level Design (HLD) |
| **Version** | 1.0 |
| **Audience** | Engineering, Architecture, Product |
| **Status** | Baseline for MVP Implementation |
| **Based On** | Vision, FRD, Use Cases, TAD, ODD, ADD, IRM |

***

# 1. System Overview

## 1.1 What Koyala Is

Koyala is a **multi-agent communication and decision intelligence platform**. Users create custom AI teams, define role-based agents with distinct prompts, submit a topic (optionally with documents), and receive structured multi-perspective analysis culminating in a consolidated decision report.

Koyala is not a single-chat LLM wrapper. Its value is **structured multi-perspective reasoning**: analysis, debate-ready opinions (future), risks, recommendations, and action items.

## 1.2 Problem Being Solved

Existing AI tools are predominantly single-agent. Real decisions involve multiple stakeholder lenses (Architect, Developer, QA, Security, Product, Manager). Users today must manually collect those perspectives. Koyala automates that by:

- Team creation and reuse
- Custom agent definition
- Orchestrated agent execution against shared context
- Aggregated final recommendation

## 1.3 Design Philosophy

| Principle | Meaning for MVP |
| --- | --- |
| **Simple MVP** | Independent (parallel) review only; no debate, memory, or RAG |
| **Agent-driven** | User agents provide opinions; system agents coordinate and summarize |
| **LLM-agnostic (future-ready)** | Spring AI abstracts the model; MVP uses OpenAI GPT only |
| **Team-based** | Discussion always runs against a selected team |
| **Extensible** | Orchestrator modes, multi-LLM, integrations, and knowledge base are planned without blocking MVP |

## 1.4 Primary User Journey (End-to-End)

```text
Authenticate
    → Create / Select Team
    → Create / Configure Agents
    → Start Discussion (topic + optional documents)
    → Orchestrator prepares context
    → Agents execute in parallel (Independent Review)
    → Responses collected & persisted
    → Summarizer Agent produces final report
    → User views discussion history / report
```

## 1.5 Target Users

| Phase | Users |
| --- | --- |
| **MVP** | Urooj, engineering team, architects, developers, QA |
| **Later** | Product managers, founders, consultants, students, researchers, public |

## 1.6 Non-Goals (MVP Explicit Exclusions)

- Voice input
- Memory across discussions
- Multi-round debate / agent-to-agent conversation
- Team templates (optional / deferred)
- Jira, GitHub, Slack, Confluence, Teams integrations
- RAG / vector database
- Multi-LLM per agent
- Sequential discussion mode

***

# 2. Component Diagram

## 2.1 Logical System Context

```text
┌─────────────────────────────────────────────────────────────────┐
│                         Client Layer                            │
│              React + TypeScript + Tailwind + ShadCN             │
│         Dashboard │ Teams │ Agents │ Discussions │ History      │
└────────────────────────────┬────────────────────────────────────┘
                             │ HTTPS / JWT
                             ▼
┌─────────────────────────────────────────────────────────────────┐
│                      API & Security Layer                       │
│         Spring Boot Controllers │ Spring Security (JWT)         │
└────────────────────────────┬────────────────────────────────────┘
                             │
         ┌───────────────────┼───────────────────┐
         ▼                   ▼                   ▼
┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐
│  Domain Services│ │ Document Engine │ │ Orchestrator    │
│  Team           │ │ Upload          │ │ Engine          │
│  Agent          │ │ Extract         │ │ Context Builder │
│  Discussion     │ │ Store metadata  │ │ Agent Executor  │
│  History        │ │                 │ │ Collector       │
│                 │ │                 │ │ Summarizer      │
└────────┬────────┘ └────────┬────────┘ └────────┬────────┘
         │                   │                   │
         │                   │                   ▼
         │                   │         ┌─────────────────┐
         │                   │         │  Spring AI      │
         │                   │         │  ChatClient     │
         │                   │         │  Prompt Assembly│
         │                   │         └────────┬────────┘
         │                   │                   │
         ▼                   ▼                   ▼
┌─────────────────────────────────────────────────────────────────┐
│                     Persistence & External                      │
│              PostgreSQL          │         OpenAI GPT (MVP)     │
└─────────────────────────────────────────────────────────────────┘
```

## 2.2 Major Components and Ownership

| Component | Responsibility | MVP In Scope |
| --- | --- | --- |
| **Frontend App** | UX for teams, agents, discussions, history, reports | Yes |
| **API Gateway (logical)** | REST endpoints; auth; request validation | Yes (Spring MVC) |
| **Team Service** | Team CRUD | Yes |
| **Agent Service** | Agent CRUD within teams; prompt storage | Yes |
| **Discussion Service** | Lifecycle, status, history queries | Yes |
| **Document Service** | Upload, type validation, text extraction, metadata | Yes |
| **Orchestrator Engine** | Context, invoke agents, collect, summarize | Yes |
| **Spring AI Layer** | Prompt → ChatClient → LLM response | Yes |
| **Summarizer (System Agent)** | Final structured report | Yes |
| **Auth Service** | Local/email login, JWT issuance | Yes |
| **PostgreSQL** | System of record | Yes |
| **Knowledge / RAG** | Semantic retrieval | No (future) |
| **Integration Hub** | Jira/Slack/GitHub | No (future) |

## 2.3 Runtime Collaboration (Discussion)

```text
Discussion Controller
        │
        ▼
Discussion Service ──creates──► Discussion + Documents (DB)
        │
        ▼
Orchestrator Engine
        │
        ├──► Document Service (extracted text)
        ├──► Context Builder (structured context package)
        ├──► Agent Executor (N parallel Spring AI calls)
        ├──► Response Collector (persist Agent Responses)
        └──► Summary Generator (Summarizer Agent → Discussion Summary)
```

***

# 3. Frontend Architecture

## 3.1 Stack

| Concern | Choice |
| --- | --- |
| Framework | React |
| Language | TypeScript |
| Styling | Tailwind CSS |
| Components | ShadCN UI |

## 3.2 Application Structure (Logical Modules)

```text
App Shell
 ├── Auth Module          (login, token storage, protected routes)
 ├── Dashboard Module     (entry: teams, recent discussions, reports)
 ├── Team Module          (list, create, edit, delete, detail)
 ├── Agent Module         (CRUD scoped to selected team)
 ├── Discussion Module    (start, upload docs, live/progress view, result)
 ├── History Module       (searchable past discussions + detail)
 └── Shared              (API client, auth interceptor, layout, toasts)
```

## 3.3 Screen Map (MVP)

| Screen | Purpose |
| --- | --- |
| Login | Local / email authentication |
| Dashboard | Navigate to teams, agents, discussions, reports |
| Teams List / Detail | Manage teams |
| Agents (per team) | Create/edit prompts and roles |
| Start Discussion | Select team, topic/question, upload documents, start |
| Discussion Result | Per-agent responses + final report sections |
| History | Browse prior discussions by topic/team/date |

## 3.4 Frontend Responsibilities

- Present domain workflows; no business orchestration logic in the browser
- Call REST APIs with JWT
- Handle upload UX (formats: PDF, DOCX, TXT, Markdown; suggested max 10 MB)
- Render discussion status (created → processing → completed / partial failure)
- Display structured report: Executive Summary, Key Findings, Recommendations, Risks, Action Items

## 3.5 Frontend Non-Responsibilities (MVP)

- Direct LLM calls
- Agent scheduling or parallelism
- Document parsing
- Summary generation logic

## 3.6 State & UX Considerations

- Discussion is an **asynchronous long-running operation** (target &lt; 60s end-to-end). UI should support status polling or equivalent progress indication.
- Partial agent failure must surface as **warnings** without hiding successful responses or the final report when summarization can still run.

***

# 4. Backend Architecture

## 4.1 Stack

| Concern | Choice |
| --- | --- |
| Runtime | Java 21 |
| Framework | Spring Boot 3.x |
| AI | Spring AI |
| Security | Spring Security + JWT |
| Persistence | Spring Data JPA |
| Database | PostgreSQL |

## 4.2 Layered Design

```text
┌──────────────────────────────────────────┐
│ Presentation     Controllers / DTOs      │
├──────────────────────────────────────────┤
│ Application      Use-case services       │
│                  Discussion orchestration│
├──────────────────────────────────────────┤
│ Domain           Team, Agent, Discussion │
│                  Document, Response,     │
│                  Summary models          │
├──────────────────────────────────────────┤
│ Infrastructure   JPA repos, file store,  │
│                  Spring AI, OpenAI, JWT  │
└──────────────────────────────────────────┘
```

## 4.3 Domain Services

### Team Service
- Create, update, delete, list, get team
- Ownership scoped to authenticated user (`created_by`)

### Agent Service
- CRUD agents belonging to a team
- Persist system prompt, description, role type, status
- Enforce team membership and agent limits (suggested max **10 agents per discussion/team** for MVP)

### Discussion Service
- Create discussion with topic, question, mode (`INDEPENDENT` for MVP)
- Track status: `CREATED` → `PROCESSING` → `COMPLETED` / `COMPLETED_WITH_WARNINGS` / `FAILED`
- Expose history and detail

### Document Service
- Accept uploads bound to a discussion
- Validate type and size
- Extract text for context building
- Store file metadata (`file_name`, `file_type`, `file_path`) and usable extracted content for the orchestrator

### Orchestrator Engine (see Section 7)
- Owns the discussion execution pipeline after creation

### Auth / User Service
- Local and email login (MVP)
- Issue and validate JWT
- Roles: `USER`, `ADMIN`

## 4.4 Cross-Cutting Concerns

| Concern | Approach |
| --- | --- |
| Validation | Request DTO validation at API boundary |
| Errors | Consistent error model; agent failures isolated from hard discussion abort when possible |
| Logging | Correlation by `discussion_id` for end-to-end tracing |
| Config | Externalize LLM keys, file storage paths, timeouts, retry counts |
| Idempotency | Avoid double-start of the same discussion processing job |

## 4.5 Concurrency Model (MVP)

- Agent invocations run **in parallel** within a discussion (Independent Review).
- Summarizer runs **after** agent wave completes (or after timeout window with partial results).
- One discussion processing pipeline per discussion instance.

***

# 5. Spring AI Integration

## 5.1 Role of Spring AI

Spring AI is the **abstraction boundary** between Koyala’s agent execution and the underlying LLM provider. Application code builds prompts and consumes responses; provider specifics stay behind Spring AI configuration.

## 5.2 MVP Provider Strategy

| Item | MVP Decision |
| --- | --- |
| Provider | OpenAI GPT |
| Same model for all agents | Yes |
| Per-agent model selection | No (future) |
| Multi-provider (Claude, Gemini, Azure OpenAI, Ollama) | Future |

## 5.3 Runtime Agent Construction

Agents are **data-driven**, not hard-coded classes for each user role. At runtime, the executor loads agent definition from the database and assembles:

```text
System Prompt (user-defined)
  + Discussion Context Package
  + Role-specific Task Directive (from orchestrator)
  + Question / Topic
        ↓
Spring AI ChatClient
        ↓
LLM
        ↓
Agent Response Text
```

## 5.4 Prompt Assembly Contract

Each user agent prompt should follow a consistent structure (from Agent Design):

1. **Role**
2. **Objective**
3. **Responsibilities**
4. **Constraints**
5. **Output Format**

Orchestrator adds a **task overlay** so agents do not all receive an identical undifferentiated ask (e.g., Architect focuses on design/scalability; QA on gaps/edge cases; Critic on failure modes).

## 5.5 System Agents via Spring AI

| System Agent | Purpose | Trigger |
| --- | --- | --- |
| **Orchestrator logic** | Coordination (primarily code/engine; may use LLM lightly for context shaping if needed) | On discussion start |
| **Summarizer Agent** | Merge all agent outputs into structured final report | After response collection |

Summarizer input is the set of agent responses (plus topic/question). Output maps to report sections: Executive Summary, Key Findings, Recommendations, Risks, Action Items.

## 5.6 Failure & Retry Policy (LLM)

| Scenario | Behavior |
| --- | --- |
| Timeout | Mark agent failed; continue others; warn in report |
| Empty response | Ignore / mark empty; continue |
| Transient LLM error | Retry **once**; then mark failed |
| Total LLM outage | Discussion fails with clear status |

## 5.7 Cost & Latency Controls (Architectural)

- Cap agents per discussion (suggested ≤ 10)
- Single round only in MVP (no debate rounds)
- Parallelize agent calls to meet **&lt; 60 seconds** discussion completion target
- Discussion start acknowledgment target **&lt; 5 seconds**

***

# 6. Database Design

## 6.1 Design Principles

- PostgreSQL is the system of record for teams, agents, discussions, documents metadata, responses, and summaries.
- No vector store in MVP.
- Documents: store file metadata and path; extracted text either persisted or regenerable—architecture must ensure orchestrator can read content at execution time.
- Soft relationships via foreign keys; cascade delete policy should protect discussion auditability (prefer restrict or soft-delete for historical discussions).

## 6.2 Entity Relationship (Logical)

```text
User (auth identity)
  │
  │ 1:N
  ▼
Team ─────────────── 1:N ──────────────► Agent
  │
  │ 1:N
  ▼
Discussion ── 1:N ──► DiscussionDocument
     │
     ├── 1:N ──► AgentResponse
     │
     └── 1:1 ──► DiscussionSummary
```

## 6.3 Core Entities (MVP)

### Team
| Field | Notes |
| --- | --- |
| id | PK |
| name | Required |
| description | Optional |
| created_by | User reference |
| created_at | Timestamp |

### Agent
| Field | Notes |
| --- | --- |
| id | PK |
| team_id | FK → Team |
| name | Display name |
| description | Role blurb |
| system_prompt | Full prompt text |
| role_type | Classification (user-defined / enum-like) |
| status | Active / inactive |
| priority | Optional ordering for future sequential mode |
| created_at | Timestamp |

### Discussion
| Field | Notes |
| --- | --- |
| id | PK |
| team_id | FK → Team |
| topic | Short title/topic |
| question | User ask |
| discussion_mode | MVP: `INDEPENDENT` |
| status | Lifecycle state |
| created_at | Timestamp |
| warnings | Optional aggregated failure notes |

### Discussion Document
| Field | Notes |
| --- | --- |
| id | PK |
| discussion_id | FK |
| file_name | Original name |
| file_type | pdf / docx / txt / md |
| file_path | Storage location |
| extracted_text / content_ref | Available to context builder |

### Agent Response
| Field | Notes |
| --- | --- |
| id | PK |
| discussion_id | FK |
| agent_id | FK |
| response | Full response body |
| status | SUCCESS / FAILED / EMPTY |
| generated_at | Timestamp |

### Discussion Summary
| Field | Notes |
| --- | --- |
| id | PK |
| discussion_id | FK (unique) |
| summary | Executive summary / key findings storage (structured fields or JSON) |
| recommendations | Text |
| risks | Text |
| action_items | Text |
| generated_at | Timestamp |

## 6.4 Auth-Related Data (MVP)

Minimal user store for local/email login and role assignment (`USER`, `ADMIN`). Password handling must follow Spring Security best practices (hashed credentials; never store plaintext).

## 6.5 Indexing & Query Needs

- List teams by `created_by`
- List agents by `team_id`
- History: discussions by user/team, ordered by `created_at`
- Discussion detail: join responses + summary + documents

## 6.6 Explicitly Out of Schema (MVP)

- Vector embeddings tables
- Cross-discussion agent memory
- Integration webhook / external ticket IDs
- Multi-round debate message transcripts

***

# 7. Orchestrator Design

## 7.1 Purpose

The Orchestrator is the **central coordinator**, not the problem solver. It ensures:

```text
Right Agent → Right Context → Right Task → Right Sequence
```

## 7.2 Internal Pipeline Modules

```text
Discussion Controller / Service
            ↓
    Context Builder
            ↓
    Agent Task Distributor
            ↓
    Agent Executor (parallel)
            ↓
    Response Collector
            ↓
    Summary Generator
            ↓
    Final Decision Report (persisted)
```

## 7.3 Discussion Lifecycle Stages

### Stage 1 — Discussion Creation
User selects team, uploads documents, enters topic/question, starts discussion.

### Stage 2 — Context Generation
Orchestrator reads topic, documents (extracted text), and builds a **Discussion Context Package**.

Example logical package:

```text
team name
discussion topic
question
document summary / extracted content
(previous context — unused in MVP)
```

### Stage 3 — Agent Selection
**MVP rule:** invoke **all agents** on the selected team (no dynamic relevance filtering).

### Stage 4 — Task Distribution
Agents do **not** receive identical undifferentiated prompts. Orchestrator attaches role-appropriate task focus while sharing the same base context.

### Stage 5 — Execution
**Independent Review (MVP):** all agents run in parallel; no agent sees another agent’s response.

### Stage 6 — Collection
Persist each response with agent identity and timestamp; record failures.

### Stage 7 — Summarization
Trigger Summarizer Agent with collected responses; persist structured final report.

## 7.4 Execution Modes Roadmap

| Mode | Behavior | Release |
| --- | --- | --- |
| **Independent Review** | Parallel; isolated opinions | MVP |
| **Sequential Review** | Ordered chain; each sees prior | Version 2 |
| **Debate Mode** | Multi-round counter-arguments → consensus | Version 2+ |

## 7.5 Failure Handling Policy

| Failure | Orchestrator Behavior |
| --- | --- |
| Single agent timeout/failure | Continue; include warning |
| Empty agent output | Skip/ignore for summary input as needed; warn |
| LLM error | One retry; then fail that agent |
| Document parse failure | Fail discussion start or continue with topic-only + warning (product choice: prefer clear fail if document was required) |
| Summarizer failure | Discussion incomplete; allow retry of summary step |

## 7.6 Performance Targets

| Metric | Target |
| --- | --- |
| Discussion start accepted | &lt; 5 seconds |
| Full discussion complete | &lt; 60 seconds |
| Agents supported | 1–10 |

## 7.7 Orchestrator Non-Goals (MVP)

- Dynamic agent selection by topic
- Cross-agent memory
- Multi-LLM routing
- Human-in-the-loop mid-discussion

***

# 8. Agent Execution Flow

## 8.1 Agent Taxonomy

### System Agents
| Agent | Role |
| --- | --- |
| Orchestrator (engine + optional LLM assist) | Control flow, context, invocation |
| Summarizer | Final consolidated report |

### User Agents (examples; user-created)
Architect, Backend Engineer, QA, Critic, Product Manager, Security, RCA Analyst, Kibana Specialist, etc.

MVP recommended starter set for Engineering Council-style teams: Architect, Backend Engineer, QA, Product Manager, Critic — plus system Summarizer.

## 8.2 Agent Lifecycle

```text
Created → Configured (prompt) → Added to Team → Invoked → Response Generated → (Archived/Inactive)
```

## 8.3 End-to-End Execution Sequence

```text
1. User starts discussion for Team T
2. System persists Discussion (status=PROCESSING)
3. Documents extracted
4. Context Package built
5. Load Agents A1..An for Team T
6. For each Ai (parallel):
     a. Build prompt = system_prompt + context + task_directive + question
     b. Call Spring AI ChatClient
     c. Persist AgentResponse (success/fail)
7. When wave complete (or partial timeout policy applied):
     a. Build summarizer input from successful responses
     b. Call Summarizer via Spring AI
     c. Persist DiscussionSummary
8. Set Discussion status COMPLETED or COMPLETED_WITH_WARNINGS
9. Frontend retrieves discussion detail + report
```

## 8.4 Independent Review Semantics

- Shared **context** and **question**
- Distinct **task directives** / system prompts per agent
- **No visibility** into peer responses during the wave
- Diversity of opinion is intentional; conflict resolution is the Summarizer’s job

## 8.5 Output Contract

### User Agent Output (logical)
- Free-form analysis aligned to role
- Preferably structured sections (recommendations, risks) guided by prompt

### Summarizer Output (required sections)
1. Executive Summary  
2. Key Findings  
3. Recommendations  
4. Risks  
5. Action Items  

## 8.6 Reuse Model

Teams and agents are reusable across many discussions. Discussions are immutable historical records after completion (edits to agent prompts do not rewrite past responses).

***

# 9. API Layer

## 9.1 Style

- RESTful JSON APIs under `/api`
- JWT Bearer authentication on protected routes
- Multipart upload for documents

## 9.2 MVP Endpoint Groups

### Teams
| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/teams` | Create team |
| GET | `/api/teams` | List teams |
| GET | `/api/teams/{id}` | Get team |
| PUT | `/api/teams/{id}` | Update team |
| DELETE | `/api/teams/{id}` | Delete team |

### Agents
| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/agents` | Create agent (includes team association) |
| GET | `/api/agents/{id}` | Get agent |
| PUT | `/api/agents/{id}` | Update agent |
| DELETE | `/api/agents/{id}` | Delete agent |
| GET | `/api/teams/{id}/agents` | List agents for team (recommended companion) |

### Discussions
| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/discussions/start` | Start discussion (team, topic, question, mode) |
| GET | `/api/discussions/{id}` | Get discussion detail (status, responses, summary) |
| GET | `/api/discussions/history` | Searchable history |

### Documents
| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/documents/upload` | Upload file(s) for a discussion |

### Auth (implied by FR-013)
| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/auth/login` | Authenticate; return JWT |
| POST | `/api/auth/register` | Optional for local signup |

## 9.3 Key API Behaviors

- `POST /discussions/start` should return quickly with discussion id and `PROCESSING` status; clients poll `GET /discussions/{id}` until terminal state.
- History supports filtering/search by topic, team, date (FR-010).
- Deletes must respect ownership and referential integrity with historical discussions (prefer soft constraints for completed discussions).

## 9.4 Report Export (FR-014)

Export of final reports (PDF / Markdown / DOCX) may be Phase-1.5 relative to core MVP must-haves; architecturally treat as a read-model transform over `DiscussionSummary` + responses. Core MVP success does not require export if history UI displays the report.

## 9.5 Error Model (Logical)

- `4xx` for validation, auth, not found, forbidden
- `5xx` for unexpected server failures
- Discussion-level partial failures expressed in resource payload (`warnings`, per-agent `status`), not only HTTP errors

***

# 10. Security Layer

## 10.1 MVP Security Stack

- Spring Security
- JWT-based authentication
- Roles: `USER`, `ADMIN`

## 10.2 Authentication

| Capability | MVP | Future |
| --- | --- | --- |
| Local login | Yes | — |
| Email login | Yes | — |
| Google OAuth | No | Yes |
| Microsoft OAuth | No | Yes |

## 10.3 Authorization Principles

- Users can only access their own teams, agents, discussions, and documents (unless `ADMIN`).
- Agent prompts are sensitive IP; protect read/write by ownership.
- Discussion history is private to the owning user/org model (single-user ownership in MVP).

## 10.4 Threat Considerations Relevant to Koyala

| Threat | Mitigation Direction |
| --- | --- |
| Unauthorized API access | JWT required; expire tokens; HTTPS |
| Prompt injection via uploaded docs / topic | Treat document text as untrusted data; constrain system prompts; sanitization/length limits |
| Malicious file upload | Type allowlist; size limit (~10 MB); malware scanning later; store outside web root |
| Data leakage across users | Strict ownership queries; no shared public teams in MVP |
| Secrets exposure | LLM API keys only in server env/config; never in frontend |
| Excessive LLM cost / abuse | Rate limits per user; agent count caps; auth required for discussions |

## 10.5 Security Agent (Product Feature vs Platform Security)

The optional **Security Expert user agent** analyzes discussion content for security risks. That is a **domain agent capability**, not a substitute for platform security controls above.

***

# 11. Deployment Architecture

## 11.1 MVP Deployment Topology (Recommended)

```text
┌──────────────────────┐
│  Browser Clients     │
└──────────┬───────────┘
           │ HTTPS
           ▼
┌──────────────────────┐
│  React Static Host   │  (CDN / Nginx / similar)
└──────────┬───────────┘
           │ API calls
           ▼
┌──────────────────────┐
│  Spring Boot App     │  (single service for MVP)
│  + Spring AI         │
│  + Orchestrator      │
└───────┬──────────┬───┘
        │          │
        ▼          ▼
┌────────────┐  ┌──────────────┐
│ PostgreSQL │  │ OpenAI API   │
└────────────┘  └──────────────┘
        │
        ▼
┌──────────────────────┐
│ File Storage         │  (local volume or object storage)
│ Discussion documents │
└──────────────────────┘
```

## 11.2 MVP Deployment Characteristics

- **Monolith backend** is intentional: simpler ops, faster delivery (4–6 week MVP goal).
- Frontend and backend may be separate deployables behind one domain/path routing.
- PostgreSQL managed or containerized.
- Document storage: filesystem volume for Alpha; migrate to object storage when multi-instance appears.
- Configuration via environment variables (DB URL, JWT secret, OpenAI key, storage path, timeouts).

## 11.3 Environments

| Environment | Purpose |
| --- | --- |
| Local | Developer machines |
| Alpha | Internal (Urooj only) |
| Beta | Engineering team |
| Production / Public | Post-MVP hardening |

## 11.4 Operability

- Health endpoints for app and DB connectivity
- Structured logs with `discussion_id`
- Metrics of interest: discussion duration, LLM latency, agent failure rate, success rate of summary generation (target ≥ 95%)

## 11.5 Scaling Limits of MVP Topology

A single Spring Boot instance with parallel in-process agent calls is sufficient for early users. Horizontal scale will require externalizing file storage, sticky-less job handling (queue), and careful LLM rate-limit management (see Section 13).

***

# 12. MVP Scope

## 12.1 MVP Product Definition

MVP is successful when a user can:

1. Create a team  
2. Create custom agents with prompts  
3. Upload documents  
4. Start a discussion  
5. Receive multiple agent responses  
6. Receive a final summary report  
7. View discussion history  

## 12.2 In Scope (Must Have)

| Area | Capabilities |
| --- | --- |
| Team Management | Create, update, delete, view, list |
| Agent Management | Create, edit, delete, view; unique prompts per agent |
| Discussion | Create with team + topic/question; Independent mode |
| Documents | PDF, DOCX, TXT, Markdown upload + extraction |
| Orchestrator | Context build, invoke all team agents, collect, summarize |
| Summary | Executive Summary, Key Findings, Recommendations, Risks, Action Items |
| History | View past discussions and responses |
| Auth | Local / email login with JWT |
| UI | Dashboard, Teams, Agents, Discussion, History |

## 12.3 Out of Scope (Explicit)

| Deferred Capability | Target Horizon |
| --- | --- |
| Agent-to-agent debate / multi-round | Version 2 |
| Sequential review mode | Version 2 |
| Memory across discussions | Version 2 |
| Team templates | Optional / Version 2 |
| RAG / vector DB | Version 3-ish / Future Architecture |
| Multi-LLM per agent | Version 3 |
| Jira, GitHub, Slack, Confluence, Teams | Version 3 |
| Voice input | Future |
| Auto agent creation | Future |
| Google / Microsoft login | Future |

## 12.4 Resolved Architecture Decisions (MVP)

| Decision | Choice |
| --- | --- |
| Parallel vs sequential | **Parallel** Independent Review |
| Debate in MVP | **No** |
| Memory in MVP | **No** |
| Who produces final decision | **Summarizer Agent** (orchestrator-triggered) |
| Max agents | **~10** (suggested) |
| Same LLM for all agents | **Yes** |
| Max document size | **~10 MB** (suggested) |

## 12.5 MVP Success Scenarios

Canonical E2E:

- Team: Engineering Council (Architect, Developer, QA, Critic)
- Upload: PRD.pdf  
- Question: Analyze PRD and suggest MVP  
- Expect: four agent opinions + final report  

Additional real-world validations: RCA review, architecture review.

## 12.6 Delivery Alignment

Implementation roadmap targets a working MVP in **4–6 weeks** via incremental sprints: foundation → teams → agents → discussions → documents → orchestrator → summary → UI polish → testing.

***

# 13. Future Scalability

## 13.1 Product Capability Evolution

```text
MVP
  Independent parallel multi-agent review + summary
        ↓
Version 2
  Sequential mode, Debate engine, Templates, Cross-discussion memory,
  Team knowledge base (lightweight)
        ↓
Version 3 / Platform
  Multi-LLM routing, Dynamic agent selection, Advanced orchestration,
  External integrations, RAG / vector retrieval, Public multi-tenant platform
```

## 13.2 Architecture Evolution Paths

### A. Orchestration Scalability
- Introduce a **job queue** (e.g., message broker) for discussion execution to decouple API latency from LLM work.
- Support multi-instance backends with distributed locks or queue workers.
- Add mode plugins: Independent / Sequential / Debate without rewriting domain services.

### B. AI Scalability
- Spring AI multi-model configuration: Architect→GPT, QA→Claude, Research→Gemini, local→Ollama.
- Token budget manager and caching for repeated document context.
- Dynamic agent selection based on topic classification.

### C. Knowledge Scalability
- Add **RAG** with `pgvector` or Qdrant.
- Team-scoped knowledge bases and agent memory stores.
- Citation-backed answers for document-heavy reviews.

### D. Integration Scalability
- Integration hub for Jira, Confluence, GitHub, Slack, Microsoft Teams.
- Inbound webhooks to auto-start discussions from PRDs or incidents.

### E. Data & Multi-Tenancy
- Move from single-owner model to organization/workspace tenancy.
- Stronger RBAC, audit trails, retention policies, export/compliance.

### F. Performance & Cost
- Parallelism with rate-limit-aware executors.
- Streaming partial agent results to UI.
- Tiered models (cheap classifiers + stronger summarizer).

## 13.3 What Must Remain Stable

To stay future-ready without premature complexity, keep these contracts stable from MVP:

1. **Team → Agents → Discussion → Responses → Summary** domain model  
2. **Orchestrator pipeline stages** (context → execute → collect → summarize)  
3. **Spring AI as the only LLM boundary**  
4. **Mode as a first-class discussion attribute** (even if only `INDEPENDENT` is implemented)  
5. **Ownership and JWT security model** as the seed for tenancy  

## 13.4 Long-Term Vision Fit

The architecture above supports evolving Koyala into a public platform where anyone can create domain-specific teams, run real discussions, and solve business, technology, education, and research problems—without rewriting the MVP core.

***

# Appendix A — Reference Documents

| Document | Contribution to this HLD |
| --- | --- |
| Vision Document | Problem, outcome, MVP boundaries, success metrics |
| Functional Requirements Document | FR-001–015 capabilities and acceptance |
| Use Cases Document | User/orchestrator flows |
| Technical Architecture Document | Stack, components, APIs, DB sketch |
| Orchestrator Design Document | Lifecycle, modes, failure, performance |
| Agent Design Document | Agent types, prompts, recommended MVP set |
| Implementation Roadmap & Milestones | Delivery sequencing and version roadmap |

# Appendix B — Architecture One-Liner

> **Koyala MVP** is a React + Spring Boot platform where a central Orchestrator runs user-defined agents in parallel via Spring AI against shared discussion context, persists all opinions in PostgreSQL, and produces a Summarizer-generated decision report—designed to extend later into debate, memory, RAG, multi-LLM, and integrations without changing the core domain spine.

***

**End of High Level Design Document v1.0**
