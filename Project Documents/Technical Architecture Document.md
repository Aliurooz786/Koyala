# Koyala - Technical Architecture Document (TAD) v1.0

## Project

**Koyala - A Multi Agent Communication Platform**

***

# 1. Architecture Philosophy

### Design Goals

✅ Simple MVP

✅ Extensible

✅ Agent Driven

✅ LLM Agnostic

✅ Team Based

✅ Future Ready

***

# 2. High Level Architecture

```text
Frontend (React)

        |

        v

Spring Boot Backend

        |

        v

Spring AI Layer

        |

        v

Orchestrator Engine

        |

        +----------------+
        |                |
        v                v

Agent Engine     Document Engine

        |

        v

OpenAI GPT

        |

        v

PostgreSQL
```

***

# 3. Technology Stack

## Frontend

```text
React

TypeScript

Tailwind CSS

ShadCN UI
```

***

## Backend

```text
Java 21

Spring Boot 3.x

Spring AI

Spring Security

Spring Data JPA
```

***

## Database

```text
PostgreSQL
```

***

## LLM

MVP

```text
OpenAI GPT
```

Future

```text
Claude

Gemini

Azure OpenAI

Ollama
```

***

# 4. Major Components

***

## Component 1 - Team Service

Responsible for:

```text
Create Team

Update Team

Delete Team

Get Team
```

***

## Component 2 - Agent Service

Responsible for:

```text
Create Agent

Update Agent

Delete Agent

Assign Agent To Team
```

***

## Component 3 - Discussion Service

Responsible for:

```text
Start Discussion

Manage Discussion

Store Responses
```

***

## Component 4 - Orchestrator Engine

Responsible for:

```text
Context Preparation

Agent Invocation

Response Collection

Summary Generation
```

***

## Component 5 - Document Service

Responsible for:

```text
PDF Upload

DOC Upload

Text Extraction

Content Summarization
```

***

# 5. Database Design (MVP)

***

## Team

```text
id

name

description

created_by

created_at
```

***

## Agent

```text
id

team_id

name

description

system_prompt

status

created_at
```

***

## Discussion

```text
id

team_id

topic

question

status

created_at
```

***

## Discussion Document

```text
id

discussion_id

file_name

file_type

file_path
```

***

## Agent Response

```text
id

discussion_id

agent_id

response

generated_at
```

***

## Discussion Summary

```text
id

discussion_id

summary

recommendations

risks

action_items
```

***

# 6. Spring AI Integration

***

## Agent Model

Har agent ko runtime pe create kiya jayega.

Example:

```text
Agent Name

Prompt

Topic

Context
```

***

Runtime Prompt:

```text
System Prompt

+
Discussion Context

+
Question
```

↓

Spring AI ChatClient

↓

LLM

↓

Response

````

---

# 7. Orchestrator Execution Flow

### Step 1

User starts discussion.

---

### Step 2

Documents upload.

---

### Step 3

Documents parsed.

---

### Step 4

Context Builder runs.

---

### Step 5

Agent Executor runs.

---

Example:

```text
Architect

Developer

QA

Critic
````

Parallel execution.

***

### Step 6

Responses stored.

***

### Step 7

Summary Agent executes.

***

### Step 8

Final report generated.

***

# 8. APIs (MVP)

## Team

```text
POST /api/teams

GET /api/teams

GET /api/teams/{id}

PUT /api/teams/{id}

DELETE /api/teams/{id}
```

***

## Agent

```text
POST /api/agents

GET /api/agents/{id}

PUT /api/agents/{id}

DELETE /api/agents/{id}
```

***

## Discussion

```text
POST /api/discussions/start

GET /api/discussions/{id}

GET /api/discussions/history
```

***

## Document

```text
POST /api/documents/upload
```

***

# 9. Security Design

MVP

```text
Spring Security

JWT Authentication
```

***

Roles

```text
ADMIN

USER
```

***

# 10. Discussion Engine Design

### Independent Mode (MVP)

```text
Topic

↓

Architect

↓

Developer

↓

QA

↓

Critic

Parallel
```

***

### Version 2

```text
Sequential Mode

Architect
↓

Developer
↓

QA
```

***

### Version 3

```text
Debate Mode

Round 1

Round 2

Round 3
```

***

# 11. Future Architecture

### Knowledge Base

```text
RAG
```

***

### Memory

```text
Agent Memory
```

***

### Vector Database

```text
pgvector

or

Qdrant
```

***

### Integrations

```text
Jira

Confluence

GitHub

Slack

Teams
```

***

# 12. MVP Deliverables

### Backend

✅ Team APIs

✅ Agent APIs

✅ Discussion APIs

✅ Document Upload

✅ Orchestrator

✅ Summary Agent

***

### Frontend

✅ Team Management

✅ Agent Management

✅ Discussion Screen

✅ History Screen

***

### AI

✅ Dynamic Agents

✅ Dynamic Prompts

✅ Summary Agent

***

# Final MVP Architecture

```text
React UI

     |

Spring Boot

     |

Spring AI

     |

Orchestrator

     |

+-------+-------+-------+

Architect Developer QA

     |

Summary Agent

     |

Final Report
