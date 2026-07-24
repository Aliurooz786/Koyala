# Koyala — Software Development Plan (SDP)

| Field | Value |
| --- | --- |
| **Project** | Koyala — Multi-Agent Communication & Decision Intelligence Platform |
| **Document Type** | Software Development Plan |
| **Version** | 1.0 |
| **Audience** | Engineering, Tech Lead, Product |
| **Stack (Backend)** | Java 21 · Spring Boot 3.x · Spring AI · Spring Security · Spring Data JPA · PostgreSQL |
| **Stack (Frontend)** | React · TypeScript · Tailwind CSS · ShadCN UI |
| **LLM (MVP)** | OpenAI GPT via Spring AI |
| **Delivery Goal** | Working MVP in 4–6 weeks |
| **Based On** | Vision, FRD, Use Cases, TAD, ODD, ADD, IRM, HLD |

***

# 1. Purpose

This plan defines **how** Koyala will be built: module boundaries, implementation order, dependencies, and per-module delivery criteria.

It does **not** contain application code. Implementation follows this plan after module kickoff.

***

# 2. Development Principles

| Principle | Practice |
| --- | --- |
| **Keep MVP small** | Independent Review only; no debate, memory, RAG, multi-LLM, or integrations |
| **Incremental delivery** | Each module ships a demonstrable vertical slice or stable platform capability |
| **Build small, test early** | Module tests before the next dependent module starts |
| **Backend-first spine** | Domain APIs and orchestrator prove value; UI catches up per module |
| **Stable contracts** | Team → Agent → Discussion → Response → Summary remains the domain spine |
| **One LLM boundary** | All model calls go through Spring AI |

***

# 3. MVP Definition (Done Criteria)

MVP is complete when a authenticated user can:

1. Create a team  
2. Create agents with distinct system prompts  
3. Upload supporting documents  
4. Start a discussion  
5. Receive parallel agent responses  
6. Receive a structured final summary report  
7. View discussion history  

**Canonical acceptance scenario**

- Team: Engineering Council (Architect, Developer, QA, Critic)  
- Upload: PRD (PDF)  
- Question: Analyze and suggest MVP scope  
- Expect: four agent opinions + final report (Executive Summary, Key Findings, Recommendations, Risks, Action Items)

***

# 4. Explicitly Out of Scope (This Plan / MVP)

| Deferred | Reason |
| --- | --- |
| Sequential / Debate modes | Version 2 |
| Cross-discussion memory | Version 2 |
| Team templates | Optional / Version 2 |
| RAG / vector DB | Future |
| Multi-LLM per agent | Version 3 |
| Jira / GitHub / Slack / Confluence | Version 3 |
| OAuth (Google / Microsoft) | Post-MVP |
| Voice input | Future |
| Report export (PDF/DOCX) | Nice-to-have after core E2E; not blocking MVP |

***

# 5. Recommended Implementation Order

```text
M0 Foundation
 → M1 Auth & Security
 → M2 Team Management
 → M3 Agent Management
 → M4 Discussion Lifecycle (no LLM yet)
 → M5 Document Engine
 → M6 Spring AI Integration
 → M7 Orchestrator & Agent Execution
 → M8 Summary Engine
 → M9 History & Discussion Read APIs (harden)
 → M10 Frontend MVP Screens
 → M11 End-to-End Hardening & Alpha
```

**Parallelism note:** Frontend shells (layout, routing) may start after M1, but feature screens should track the matching backend module. Do not start M7 until M3, M4, M5, and M6 are green.

***

# 6. Module Dependency Map

```text
                    ┌─────────────┐
                    │ M0 Foundation│
                    └──────┬──────┘
                           │
                    ┌──────▼──────┐
                    │ M1 Auth     │
                    └──────┬──────┘
                           │
              ┌────────────┼────────────┐
              ▼            ▼            │
        ┌─────────┐  ┌─────────┐       │
        │ M2 Team │─►│ M3 Agent│       │
        └────┬────┘  └────┬────┘       │
             │            │            │
             └─────┬──────┘            │
                   ▼                   │
            ┌─────────────┐            │
            │ M4 Discussion│◄──────────┘
            └──────┬──────┘
                   │
            ┌──────▼──────┐
            │ M5 Documents│
            └──────┬──────┘
                   │
            ┌──────▼──────┐
            │ M6 Spring AI│
            └──────┬──────┘
                   │
            ┌──────▼──────────────┐
            │ M7 Orchestrator +   │
            │    Agent Execution  │
            └──────┬──────────────┘
                   │
            ┌──────▼──────┐
            │ M8 Summary  │
            └──────┬──────┘
                   │
            ┌──────▼──────┐     ┌──────────────┐
            │ M9 History  │────►│ M10 Frontend │
            └──────┬──────┘     └──────┬───────┘
                   │                   │
                   └─────────┬─────────┘
                             ▼
                    ┌────────────────┐
                    │ M11 E2E Alpha  │
                    └────────────────┘
```

| Module | Depends On | Blocks |
| --- | --- | --- |
| M0 | — | Everything |
| M1 | M0 | All protected APIs / UI login |
| M2 | M1 | M3, M4, team UI |
| M3 | M2 | M7 (needs agents to invoke) |
| M4 | M1, M2 | M5, M7, M9 |
| M5 | M4 | M7 context quality |
| M6 | M0 | M7, M8 |
| M7 | M3, M4, M5, M6 | M8 |
| M8 | M7 | MVP complete path |
| M9 | M4, M7, M8 | History UI |
| M10 | M1–M9 APIs (incremental) | Usable product |
| M11 | M10 | Alpha release |

***

# 7. Module Plans

***

## Module M0 — Project Foundation

### Goal
Establish a runnable Spring Boot + PostgreSQL baseline with project structure, configuration, and health checks so subsequent modules plug into a stable platform.

### Scope
**In**
- Spring Boot 3.x application skeleton (Java 21)
- PostgreSQL connectivity via Spring Data JPA
- Application profiles (`local`, `alpha`)
- Centralized exception / response error shape (minimal)
- Actuator or equivalent health endpoint
- Flyway/Liquibase (or equivalent) migration baseline
- Logging conventions (`discussion_id` ready later)
- Frontend repo/app bootstrap (React + TS + Tailwind + ShadCN layout shell) — optional parallel track

**Out**
- Domain features, auth business rules, LLM calls

### Entities
None domain-specific. Migration tooling + empty schema baseline only.

### APIs
| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/actuator/health` (or `/api/health`) | Liveness / readiness |

### Services
| Service | Responsibility |
| --- | --- |
| Configuration | Datasource, JPA, profile-specific properties |
| Migration runner | Schema versioning |

### Testing Strategy
- Application context loads against test PostgreSQL (Testcontainers or embedded-compatible approach)
- Health endpoint returns UP with DB connected
- Smoke: app starts locally with documented env vars

### Git Commit Suggestion
```text
chore: bootstrap Spring Boot app with PostgreSQL and health checks
```

***

## Module M1 — Auth & Security

### Goal
Enable local/email authentication with JWT so all subsequent APIs can enforce ownership and roles.

### Scope
**In**
- User registration (if required for Alpha) and login
- Password hashing
- JWT issuance and validation filter
- Roles: `USER`, `ADMIN`
- Protect `/api/**` except auth/health
- Current-user resolution for ownership checks

**Out**
- Google / Microsoft OAuth
- Organization / multi-tenant RBAC
- Refresh-token rotation complexity beyond MVP needs

### Entities
| Entity | Key Fields |
| --- | --- |
| User | id, email, password_hash, role, created_at |

### APIs
| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/auth/register` | Create local user (if enabled) |
| POST | `/api/auth/login` | Authenticate; return JWT |
| GET | `/api/auth/me` | Current user profile (recommended) |

### Services
| Service | Responsibility |
| --- | --- |
| AuthService | Register, authenticate, issue token |
| UserDetails / UserService | Load user for Spring Security |
| JwtService | Create / parse / validate tokens |
| SecurityConfig | Filter chain, CORS, endpoint rules |

### Testing Strategy
- Unit: password hash verification; JWT claim contents
- Integration: register → login → access protected endpoint; reject invalid/expired token
- Negative: wrong password, duplicate email, missing Authorization header

### Git Commit Suggestion
```text
feat(auth): add local login with JWT and role-based API protection
```

***

## Module M2 — Team Management

### Goal
Deliver full team CRUD owned by the authenticated user — the first reusable domain object for discussions.

### Scope
**In**
- Create, list, get, update, delete team
- Ownership via `created_by`
- Validation: required name; sensible length limits

**Out**
- Team templates
- Shared / public teams
- Soft-delete policy beyond simple delete rules (document behavior if team has discussions)

### Entities
| Entity | Key Fields |
| --- | --- |
| Team | id, name, description, created_by, created_at |

### APIs
| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/teams` | Create team |
| GET | `/api/teams` | List current user’s teams |
| GET | `/api/teams/{id}` | Get team |
| PUT | `/api/teams/{id}` | Update team |
| DELETE | `/api/teams/{id}` | Delete team |

### Services
| Service | Responsibility |
| --- | --- |
| TeamService | CRUD + ownership enforcement |
| TeamRepository | Persistence |
| TeamController | HTTP mapping / DTO validation |

### Testing Strategy
- Unit: ownership reject for non-owner
- Integration: full CRUD happy path
- Negative: delete unknown id; update another user’s team → 403/404
- Repository: unique constraints if any

### Git Commit Suggestion
```text
feat(teams): implement owned team CRUD APIs
```

***

## Module M3 — Agent Management

### Goal
Allow users to create and manage role-based agents inside a team, including editable system prompts.

### Scope
**In**
- Agent CRUD scoped to a team
- Fields: name, description, system_prompt, role_type, status
- List agents by team
- Suggested cap awareness (≤ 10 agents per team for MVP discussions)

**Out**
- Per-agent LLM model selection
- Agent memory
- Auto-generated agents
- Hard-coded only agent types (agents remain data-driven)

### Entities
| Entity | Key Fields |
| --- | --- |
| Agent | id, team_id, name, description, system_prompt, role_type, status, priority (optional), created_at |

### APIs
| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/agents` | Create agent (with team_id) |
| GET | `/api/agents/{id}` | Get agent |
| PUT | `/api/agents/{id}` | Update agent |
| DELETE | `/api/agents/{id}` | Delete agent |
| GET | `/api/teams/{id}/agents` | List agents for team |

### Services
| Service | Responsibility |
| --- | --- |
| AgentService | CRUD; verify team ownership; validate prompt non-empty |
| AgentRepository | Persistence |
| AgentController | HTTP / DTOs |

### Testing Strategy
- Integration: create agents under owned team; reject foreign team
- Validation: empty prompt rejected
- List by team returns only that team’s agents
- Delete agent does not cascade-break historical responses later (document FK strategy)

### Git Commit Suggestion
```text
feat(agents): add team-scoped agent CRUD with system prompts
```

***

## Module M4 — Discussion Lifecycle (Without LLM)

### Goal
Introduce discussion as a first-class entity with status machine and start/read APIs, **without** invoking the LLM yet — enables upload attachment and later orchestration hooks.

### Scope
**In**
- Create discussion: team_id, topic, question, mode=`INDEPENDENT`
- Status: `CREATED` → `PROCESSING` → `COMPLETED` / `COMPLETED_WITH_WARNINGS` / `FAILED`
- Get discussion by id (skeleton payload)
- Ownership via team ownership
- Placeholder hook for “start processing” (no-op or status flip only until M7)

**Out**
- Agent invocation
- Summary generation
- Debate / sequential modes

### Entities
| Entity | Key Fields |
| --- | --- |
| Discussion | id, team_id, topic, question, discussion_mode, status, warnings, created_at, created_by (recommended) |

### APIs
| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/discussions/start` | Create discussion; return id + status |
| GET | `/api/discussions/{id}` | Get discussion detail (status-focused) |

### Services
| Service | Responsibility |
| --- | --- |
| DiscussionService | Create, load, status transitions, ownership |
| DiscussionRepository | Persistence |
| DiscussionController | Start / get endpoints |

### Testing Strategy
- Create discussion for owned team with agents present (or allow zero agents until M7 validates)
- Unauthorized team → forbidden
- Status transitions are valid only through service methods
- GET returns created discussion metadata

### Git Commit Suggestion
```text
feat(discussions): add discussion lifecycle and start/get APIs
```

***

## Module M5 — Document Engine

### Goal
Accept discussion-linked document uploads, validate types/size, extract text, and make content available for context building.

### Scope
**In**
- Upload PDF, DOCX, TXT, Markdown
- Suggested max size ~10 MB
- Store file metadata + path
- Extract text for orchestrator consumption
- Associate documents to discussion

**Out**
- OCR for scanned PDFs (unless trivial)
- RAG chunking / embeddings
- Virus scanning (note as Alpha follow-up)

### Entities
| Entity | Key Fields |
| --- | --- |
| DiscussionDocument | id, discussion_id, file_name, file_type, file_path, extracted_text (or content_ref), uploaded_at |

### APIs
| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/documents/upload` | Multipart upload bound to discussion_id |
| GET | `/api/discussions/{id}/documents` | List documents (recommended) |

### Services
| Service | Responsibility |
| --- | --- |
| DocumentService | Validate, store, persist metadata |
| TextExtractionService | PDF/DOCX/TXT/MD → plain text |
| FileStorageService | Local volume (MVP); path abstraction for later object storage |
| DocumentController | Upload endpoint |

### Testing Strategy
- Unit: extractor returns non-empty text for fixture files per type
- Integration: upload → metadata persisted → text readable by service
- Negative: unsupported type, oversized file, upload to foreign discussion
- Cleanup: orphaned files not left on failed DB write (best-effort)

### Git Commit Suggestion
```text
feat(documents): add upload, storage, and text extraction for discussions
```

***

## Module M6 — Spring AI Integration

### Goal
Prove a single, configurable Spring AI ChatClient path to OpenAI GPT that higher modules can reuse for user agents and the summarizer.

### Scope
**In**
- Spring AI dependency and OpenAI configuration via env
- Shared ChatClient / prompt-calling facade
- Timeout and single-retry policy helpers
- Simple “ping” or internal diagnostic call (dev-only) optional
- Structured logging of token/latency metrics (minimal)

**Out**
- Multi-provider routing
- Per-agent model binding
- Production prompt libraries for all roles (those live in M7/M8)

### Entities
None new. Configuration properties only (e.g., API key, model name, timeouts).

### APIs
None public required. Optional:
| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/admin/ai/health` | Admin-only LLM reachability check |

### Services
| Service | Responsibility |
| --- | --- |
| LlmClient / ChatFacade | Send system+user messages; return text |
| LlmRetryPolicy | One retry on transient failure |
| AiConfig | Beans for ChatClient / OpenAI |

### Testing Strategy
- Unit: retry invoked once then fails; empty response handling contract
- Integration (optional gated): live call behind profile `ai-it` with real key
- Contract tests with mocked ChatClient for downstream modules

### Git Commit Suggestion
```text
feat(ai): integrate Spring AI ChatClient with OpenAI and retry policy
```

***

## Module M7 — Orchestrator & Agent Execution

### Goal
Run Independent Review: build discussion context, invoke all team agents in parallel via Spring AI, persist each response, and tolerate partial failures.

### Scope
**In**
- Context Builder (topic, question, document text/summary, team name)
- Invoke **all** active agents on the team (MVP selection rule)
- Task directive overlay per role/prompt (not identical undifferentiated asks)
- Parallel execution
- Persist AgentResponse (SUCCESS / FAILED / EMPTY)
- Update discussion status; accumulate warnings
- Performance targets: start &lt; 5s acknowledgment; full wave aiming &lt; 60s overall with M8

**Out**
- Sequential mode
- Debate rounds
- Dynamic agent selection
- Peer response visibility

### Entities
| Entity | Key Fields |
| --- | --- |
| AgentResponse | id, discussion_id, agent_id, response, status, generated_at |
| (uses) Discussion, Agent, DiscussionDocument | — |

### APIs
Uses existing:
| Method | Path | Behavior Change |
| --- | --- | --- |
| POST | `/api/discussions/start` | Triggers async/sync processing pipeline |
| GET | `/api/discussions/{id}` | Includes agent responses + status/warnings |

No separate “invoke” public API required for MVP.

### Services
| Service | Responsibility |
| --- | --- |
| OrchestratorService | Pipeline coordinator |
| ContextBuilder | Build context package |
| AgentTaskDistributor | Role/task overlay |
| AgentExecutor | Parallel Spring AI calls |
| ResponseCollector | Persist responses; record failures |
| DiscussionService | Status updates |

### Testing Strategy
- Unit: context package contents; failure → warning continuation
- Integration with mocked LLM: N agents → N responses persisted
- Partial failure: one agent fails → discussion continues
- Empty team: clear validation error before processing
- Concurrency: parallel calls do not corrupt response rows
- Timeout behavior matches policy (fail agent, continue)

### Git Commit Suggestion
```text
feat(orchestrator): run parallel independent agent reviews and store responses
```

***

## Module M8 — Summary Engine

### Goal
After agent responses are collected, invoke the Summarizer (system agent) to produce the final structured decision report and persist it.

### Scope
**In**
- Summarizer prompt contract
- Input: successful agent responses + topic/question
- Output sections: Executive Summary, Key Findings, Recommendations, Risks, Action Items
- Persist DiscussionSummary
- Set terminal discussion status (`COMPLETED` or `COMPLETED_WITH_WARNINGS`)
- Summarizer failure → discussion not falsely marked complete; allow retry path (internal or admin)

**Out**
- Multi-round consensus algorithms
- Human editing workflow for reports
- Export file generation

### Entities
| Entity | Key Fields |
| --- | --- |
| DiscussionSummary | id, discussion_id (unique), summary, recommendations, risks, action_items, key_findings (or embedded), generated_at |

### APIs
| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/discussions/{id}` | Include summary payload when available |
| POST | `/api/discussions/{id}/summary/retry` | Optional MVP-hardening endpoint |

### Services
| Service | Responsibility |
| --- | --- |
| SummaryGenerator / SummarizerService | Build summarizer prompt; call Spring AI; map sections |
| DiscussionSummaryRepository | Persistence |
| OrchestratorService | Trigger summarizer after collection |

### Testing Strategy
- Unit: section mapping from model output (tolerant parser)
- Integration (mocked LLM): responses present → summary row created
- No successful agent responses → defined behavior (fail or minimal summary + warning)
- Idempotent retry does not duplicate summary rows (upsert / 1:1)

### Git Commit Suggestion
```text
feat(summary): generate and persist structured discussion decision reports
```

***

## Module M9 — History & Discussion Read Model

### Goal
Make past discussions searchable/listable with full detail for audit and reuse of results.

### Scope
**In**
- History list API with filters (topic, team, date)
- Detail view data: topic, team, agents used, documents metadata, responses, summary, warnings
- Stable read DTOs for frontend

**Out**
- Cross-user shared history
- Full-text search engine (simple DB `ILIKE` / indexes enough for MVP)
- Analytics dashboards

### Entities
No new tables required if M4–M8 complete. Optional indexes on `discussion.created_at`, `team_id`, `topic`.

### APIs
| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/discussions/history` | Paginated/searchable history |
| GET | `/api/discussions/{id}` | Full detail (hardened DTO) |

### Services
| Service | Responsibility |
| --- | --- |
| DiscussionQueryService | History filters, pagination, ownership |
| DiscussionMapper | Aggregate responses + summary + documents |

### Testing Strategy
- Integration: multiple discussions → history ordered by date
- Filters by team/topic
- User A cannot see User B history
- Completed discussion returns responses + summary

### Git Commit Suggestion
```text
feat(history): add searchable discussion history and detail read APIs
```

***

## Module M10 — Frontend MVP Screens

### Goal
Deliver a usable UI for the full MVP journey against the completed APIs.

### Scope
**In**
- Login
- Dashboard navigation
- Teams list/create/edit/delete
- Agents per team (CRUD + prompt editor)
- Start discussion (topic, question, uploads)
- Discussion progress (poll status) + results (responses + report sections)
- History list + detail

**Out**
- Pixel-perfect marketing site
- Real-time websocket streaming (polling is enough)
- Template gallery

### Entities
N/A (client models mirroring API DTOs): Team, Agent, Discussion, Document, AgentResponse, Summary.

### APIs
Consumes all MVP APIs from M1–M9. No new backend APIs required unless minor BFF conveniences.

### Services (Client)
| Module / Service | Responsibility |
| --- | --- |
| ApiClient | Axios/fetch + JWT interceptor |
| AuthContext | Token storage, route guards |
| Teams/Agents/Discussions hooks | Data fetching & mutations |
| DiscussionPoller | Poll until terminal status |

### Testing Strategy
- Component tests for critical forms (team create, agent prompt, start discussion)
- Manual E2E checklist matching canonical MVP scenario
- Error states: upload failure, partial agent warnings visible

### Git Commit Suggestion
```text
feat(ui): ship MVP screens for teams, agents, discussions, and history
```

*(Prefer smaller commits per screen if delivering incrementally, e.g. `feat(ui): add team management screens`.)*

***

## Module M11 — End-to-End Hardening & Alpha

### Goal
Stabilize the vertical slice for Alpha (Urooj-only), meet success metrics, and document runbooks.

### Scope
**In**
- E2E test of canonical PRD scenario
- Timeout/retry tuning
- Rate-limit / agent-count guardrails
- Logging correlation by `discussion_id`
- Env/runbook for Alpha deploy
- Fix P0/P1 defects from internal dogfood

**Out**
- Public launch
- Horizontal scaling / queue workers (document as next architecture step)

### Entities
None new.

### APIs
No new feature APIs; possibly operational endpoints already introduced.

### Services
Cross-cutting hardening only (config, observability, validation limits).

### Testing Strategy
| Layer | Focus |
| --- | --- |
| Unit | Services, validators, prompt builders |
| Integration | DB + document parse + mocked AI pipeline |
| E2E | Create team → agents → upload PRD → discuss → summary |
| Non-functional | Discussion &lt; 60s target under typical agent count; summary success ≥ 95% in dogfood |

### Git Commit Suggestion
```text
chore(release): harden MVP for alpha and document runbook
```

***

# 8. Cross-Cutting Delivery Rules

## 8.1 Definition of Done (Every Module)
- Scope items implemented and reviewed  
- Automated tests for the module’s Testing Strategy added and passing  
- APIs documented (OpenAPI sketch or README endpoint list)  
- Migrations applied cleanly on empty DB  
- No secrets committed  
- Commit message matches the module suggestion style  

## 8.2 Branching (Suggested)
- `main` — stable  
- `feature/<module-id>-short-name` — module work  
- Merge only when module DoD met  

## 8.3 Suggested Calendar (4–6 Weeks)

| Week | Modules | Outcome |
| --- | --- | --- |
| 1 | M0, M1, M2 | Auth + Teams working |
| 2 | M3, M4, M5 | Agents + Discussions + Documents |
| 3 | M6, M7 | Parallel agent responses live |
| 4 | M8, M9, M10 (core screens) | Full report + usable UI |
| 5–6 | M10 polish, M11 | Alpha-ready MVP |

Compress or expand based on team size; **do not** pull Version 2 features into this window.

***

# 9. Risk Register (Development)

| Risk | Impact | Mitigation in this plan |
| --- | --- | --- |
| Scope creep (debate, RAG, integrations) | MVP slips | Hard out-of-scope list; gate in M11 review |
| LLM cost / latency | Slow or expensive discussions | Cap agents ≤ 10; single round; parallelize; one retry only |
| Document parse fragility | Bad context | Fixture tests per format; fail clear on extract errors |
| Building UI before APIs stabilize | Rework | Backend modules lead; UI tracks API contracts |
| Orchestrator complexity early | Delay | M4 lifecycle without LLM first; M7 only after M6 proven |

***

# 10. Post-MVP Backlog (Not Scheduled Here)

1. Sequential Review mode  
2. Debate / multi-round engine  
3. Team templates  
4. Discussion memory / team knowledge base  
5. RAG (`pgvector` or Qdrant)  
6. Multi-LLM routing  
7. OAuth providers  
8. External integrations (Jira, GitHub, Slack, Confluence, Teams)  
9. Report export (PDF / Markdown / DOCX)  
10. Job queue for multi-instance orchestration  

***

# 11. Traceability Summary

| FR / Capability | Primary Module(s) |
| --- | --- |
| FR-001 Team Management | M2 |
| FR-002 Agent Management | M3 |
| FR-004 Discussion Creation | M4, M7 |
| FR-005 Context Upload | M5 |
| FR-006 Orchestrator Processing | M7 |
| FR-007 Agent Execution | M7 |
| FR-008 Response Aggregation | M7 |
| FR-009 Summary Generation | M8 |
| FR-010 Discussion History | M9 |
| FR-011 Independent Mode only | M4, M7 |
| FR-012 Dashboard | M10 |
| FR-013 Authentication | M1 |
| FR-015 Error Handling | M7, M8, M11 |

***

# 12. Plan One-Liner

> Build Koyala as twelve incremental modules from foundation through Alpha: lock auth and team/agent CRUD first, add discussion and documents without LLM, prove Spring AI, then ship parallel orchestration and summarization, wrap with history + UI, and harden — keeping MVP strictly to Independent Review on Spring Boot, Spring AI, and PostgreSQL.

***

**End of Software Development Plan v1.0**
