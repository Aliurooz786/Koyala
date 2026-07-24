
# Koyala - Functional Requirements Document (FRD) v1.0

## Project

**Koyala - A Multi Agent Communication Platform**

***

# 1. Overview

Koyala ek platform hoga jahan user:

* Team create kar sake
* Agents create kar sake
* Agent prompts define kar sake
* Discussions start kar sake
* Documents upload kar sake
* AI agents se analysis karwa sake
* Final decision report generate kar sake

***

# FR-001 Team Management

## Description

System shall allow users to manage teams.

### Capabilities

```text
Create Team

Update Team

Delete Team

View Team
```

### Team Fields

```text
Team Name

Description

Created By

Created Date
```

### Acceptance Criteria

```text
User team create kar sake

User multiple teams create kar sake

Team list dekh sake
```

***

# FR-002 Agent Management

## Description

System shall allow users to create and manage agents inside a team.

### Agent Fields

```text
Agent Name

Description

System Prompt

Role Type

Status
```

### Supported Operations

```text
Create Agent

Edit Agent

Delete Agent

View Agent
```

### Acceptance Criteria

```text
Ek team me multiple agents allowed

Har agent ka prompt alag ho
```

***

# FR-003 Team Templates

## Description

System shall support reusable team templates.

### Examples

```text
Engineering Team

RCA Team

Product Team

Startup Team
```

### Acceptance Criteria

```text
User template select karke team create kar sake
```

### MVP

```text
Optional
```

***

# FR-004 Discussion Creation

## Description

User discussion start kar sake.

### Inputs

```text
Selected Team

Topic

Question

Discussion Mode
```

### Example

```text
Analyze attached PRD

Suggest MVP scope
```

### Acceptance Criteria

```text
Discussion successfully create ho
```

***

# FR-005 Context Upload

## Description

User discussion ke saath documents upload kar sake.

### Supported Formats

```text
PDF

DOCX

TXT

Markdown
```

### Acceptance Criteria

```text
System uploaded files read kar sake
```

***

# FR-006 Orchestrator Processing

## Description

Orchestrator discussion ko manage karega.

### Responsibilities

```text
Read Topic

Read Documents

Prepare Context

Select Agents

Generate Tasks

Invoke Agents
```

### Acceptance Criteria

```text
All selected agents invoked successfully
```

***

# FR-007 Agent Execution

## Description

Agents assigned task ko process karenge.

### Inputs

```text
Agent Prompt

Discussion Topic

Documents

Context
```

### Outputs

```text
Agent Response

Reasoning

Recommendations
```

***

# FR-008 Response Aggregation

## Description

System all agent responses collect karega.

### Aggregation Data

```text
Agent Name

Response

Timestamp
```

### Acceptance Criteria

```text
All responses discussion record me stored ho
```

***

# FR-009 Summary Generation

## Description

System final discussion report banayega.

### Output Sections

```text
Executive Summary

Key Findings

Recommendations

Risks

Action Items
```

### Acceptance Criteria

```text
Single consolidated report generate ho
```

***

# FR-010 Discussion History

## Description

User previous discussions dekh sake.

### Information

```text
Topic

Team

Agents Used

Date

Summary
```

### Acceptance Criteria

```text
History searchable ho
```

***

# FR-011 Discussion Modes

## Mode 1

### Independent Review

```text
Sab agents independently answer karenge
```

***

## Mode 2

### Sequential Review

```text
Architect

↓

Developer

↓

QA
```

***

### MVP

```text
Independent Review Only
```

***

# FR-012 User Dashboard

## Description

User dashboard se:

```text
Teams

Agents

Discussions

Reports
```

manage kar sake.

***

# FR-013 Authentication

## Description

User login kar sake.

### MVP

```text
Local Login

Email Login
```

### Future

```text
Google Login

Microsoft Login
```

***

# FR-014 Report Export

## Description

Final discussion reports export ho sake.

### Formats

```text
PDF

Markdown

DOCX
```

***

# FR-015 Error Handling

## Description

Agent failure ki situation handle ki jaye.

### Example

```text
QA Agent Failed

↓

Discussion continue kare

↓

Final report me warning show kare
```

***

# MVP Requirements (Version 1)

### Must Have

✅ Team Management

✅ Agent Management

✅ Discussion Creation

✅ Document Upload

✅ Orchestrator

✅ Agent Execution

✅ Final Summary

✅ Discussion History

***

### Not Required

❌ Agent Debate

❌ Memory

❌ Team Templates

❌ Jira Integration

❌ GitHub Integration

❌ Slack Integration

❌ RAG

❌ Multi-LLM Support

***

# Open Questions

### OQ-1

```text
Ek discussion me max kitne agents allowed?
```

Suggested:

```text
10
```

***

### OQ-2

```text
Kya har agent same LLM use karega?
```

Suggested MVP:

```text
Yes
```

***

### OQ-3

```text
Documents ka max size kya hoga?
```

Suggested:

```text
10 MB
```

