# Koyala - Orchestrator Design Document (ODD) v1.0

## Project

**Koyala - A Multi Agent Communication Platform**

***

# 1. Purpose

Orchestrator Koyala ka central coordinator hoga.

Iska kaam khud problem solve karna nahi hai.

Iska kaam hoga:

```text
Right Agent

Right Context

Right Task

Right Sequence
```

ensure karna.

***

# 2. Responsibilities

Orchestrator:

✅ Topic receive karega

✅ Uploaded documents read karega

✅ Discussion context prepare karega

✅ Relevant agents invoke karega

✅ Responses collect karega

✅ Summary agent ko trigger karega

✅ Final report generate karwayega

***

# 3. High Level Flow

```text
User

↓

Team Selected

↓

Topic Submitted

↓

Document Analysis

↓

Context Preparation

↓

Agent Invocation

↓

Response Collection

↓

Summary Agent

↓

Final Decision Report
```

***

# 4. Discussion Lifecycle

## Stage 1 - Discussion Creation

User:

```text
Select Team

↓

Upload Documents

↓

Enter Question

↓

Start Discussion
```

***

## Stage 2 - Context Generation

Orchestrator:

```text
Read Topic

Read Documents

Extract Key Information

Create Discussion Context
```

***

Example:

Input:

```text
Analyze DevFuel PRD
```

Generated Context:

```text
Project:
DevFuel

Goal:
Nutrition Tracking

Documents:
PRD

Question:
Suggest MVP Scope
```

***

## Stage 3 - Agent Task Distribution

Orchestrator sab agents ko same prompt nahi bhejega.

Ye project ka sabse important concept hai.

***

### Architect Agent

Task:

```text
Analyze architecture.

Focus on:
- System Design
- Components
- Scalability
```

***

### Product Manager

Task:

```text
Analyze user value.

Focus on:
- MVP
- Prioritization
```

***

### QA Agent

Task:

```text
Identify:

- Missing requirements
- Risks
- Edge cases
```

***

### Critic Agent

Task:

```text
Challenge assumptions.

Identify why proposal may fail.
```

***

# 5. Agent Selection Logic

## MVP

Simple.

```text
Team Selected

↓

Invoke All Agents
```

***

Example:

Team:

```text
Architect

Developer

QA

Critic
```

All invoked.

***

## Future Version

Dynamic Selection.

Example:

```text
Topic:
UI Design

↓

UI Expert selected

↓

Kibana Expert skipped
```

***

# 6. Execution Modes

***

## Mode 1 - Independent Review

### MVP ✅

Flow:

```text
Context

↓

Architect

Developer

QA

Critic

(all parallel)
```

No agent sees other responses.

***

Benefits:

```text
Fast

Cheaper

Simple
```

***

## Mode 2 - Sequential Review

### Version 2

Flow:

```text
Architect

↓

Developer

↓

QA

↓

Critic
```

Each agent sees previous response.

***

Benefits:

```text
Better reasoning

More realistic
```

***

## Mode 3 - Debate Mode

### Version 2

Flow:

```text
Round 1

↓

Responses

↓

Counter Arguments

↓

Round 2

↓

Consensus
```

***

Example:

```text
Architect:
Use Microservices.

Developer:
Monolith is sufficient.

Critic:
Microservices increase cost.

Architect:
Agree. Monolith for MVP.
```

***

# 7. Context Package Structure

Orchestrator har agent ko structured context dega.

***

Context:

```text
Team Name

Discussion Topic

Question

Uploaded Documents Summary

Previous Context
```

***

Example:

```json
{
  "team":"Engineering Council",
  "topic":"DevFuel MVP",
  "question":"Suggest MVP scope",
  "documentSummary":"PRD uploaded"
}
```

***

# 8. Response Collection

Har agent ka output standard format me store hoga.

Example:

```json
{
  "agent":"Architect",
  "response":"Text",
  "generatedAt":"timestamp"
}
```

***

# 9. Summary Generation

Sab responses complete hone ke baad.

Orchestrator:

```text
Collect Responses

↓

Send To Summary Agent

↓

Generate Final Report
```

***

# 10. Final Report Structure

## Section 1

Executive Summary

***

## Section 2

Key Findings

***

## Section 3

Recommendations

***

## Section 4

Risks

***

## Section 5

Action Items

***

Example:

```text
Executive Summary

DevFuel MVP should focus on
Text Logging only.

Recommendations

Implement Telegram integration.

Risks

User engagement may drop.

Action Items

Build parser module first.
```

***

# 11. Failure Handling

## Scenario 1

Agent Timeout

```text
QA Agent Failed

↓

Continue Discussion

↓

Show Warning
```

***

## Scenario 2

One Agent Produces Empty Output

```text
Ignore Response

↓

Continue Workflow
```

***

## Scenario 3

LLM Error

```text
Retry Once

↓

Mark Failed
```

***

# 12. Discussion History

Orchestrator stores:

```text
Topic

Team

Documents

Agent Responses

Summary
```

***

Purpose:

```text
View old discussions

Export reports

Audit decisions
```

***

# 13. Future Enhancements

## Debate Engine

```text
Agent → Agent Discussion
```

***

## Memory Engine

```text
Agents remember past discussions
```

***

## Team Knowledge Base

```text
Team specific memories
```

***

## Multi LLM Support

```text
Architect → GPT

QA → Claude

Research → Gemini
```

***

# 14. Performance Targets

### Discussion Start

```text
< 5 Seconds
```

### Complete Discussion

```text
< 60 Seconds
```

### Supported Agents

```text
1 - 10 agents
```

***

# 15. MVP Orchestrator Architecture

```text
User

↓

Discussion Controller

↓

Context Builder

↓

Agent Executor

↓

Response Collector

↓

Summary Generator

↓

Final Report
```

***

# Open Design Decisions

### ODD-01

```text
Parallel vs Sequential?
```

Recommendation:

✅ Parallel for MVP

***

### ODD-02

```text
Debate Mode in MVP?
```

Recommendation:

❌ No

***

### ODD-03

```text
Memory in MVP?
```

Recommendation:

❌ No

***

# Conclusion

**Koyala MVP Philosophy**

```text
Simple Teams

Simple Agents

Parallel Discussions

Central Orchestrator

Single Final Decision Report
```

***

✅ **Document 5 Complete**

Bhai ab hamare paas foundation ready hai:

1. ✅ Vision Document
2. ✅ Use Cases Document
3. ✅ Functional Requirements Document
4. ✅ Agent Design Document
5. ✅ Orchestrator Design Document

Ab professional projects me next document aata hai:

**Technical Architecture Document (TAD)**
