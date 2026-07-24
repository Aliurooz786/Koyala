
# Koyala - Use Cases Document (v1)

## Purpose

Ye document define karta hai ki user Koyala platform me kya-kya actions perform kar sakta hai.

***

# Use Case 1 - Create Team

## Actor

User

## Goal

Nayi AI team create karna.

## Flow

```text
User clicks "Create Team"

↓

Enters Team Name

↓

Enters Team Description

↓

Clicks Save

↓

Team Created
```

## Example

```text
Team Name:
Engineering Council

Description:
Software Design Discussion Team
```

***

# Use Case 2 - Add Agent To Team

## Actor

User

## Goal

Team ke andar custom agent banana.

## Flow

```text
Select Team

↓

Add Agent

↓

Enter Agent Name

↓

Enter Description

↓

Enter System Prompt

↓

Save Agent
```

## Example

```text
Name:
Architect

Description:
System Design Expert

Prompt:
You are a senior software architect...
```

***

# Use Case 3 - View Team

## Actor

User

## Goal

Existing team aur agents dekhna.

## Flow

```text
My Teams

↓

Select Team

↓

View Agents
```

***

# Use Case 4 - Edit Agent

## Actor

User

## Goal

Agent prompt ya role update karna.

## Flow

```text
Select Agent

↓

Modify Prompt

↓

Save
```

***

# Use Case 5 - Start Discussion

## Actor

User

## Goal

Kisi topic par team discussion shuru karna.

## Flow

```text
Select Team

↓

Enter Topic

↓

Click Start Discussion
```

## Example

```text
Topic:

Analyze this PRD
and suggest MVP scope.
```

***

# Use Case 6 - Upload Context

## Actor

User

## Goal

Discussion ke liye supporting documents dena.

## Flow

```text
Start Discussion

↓

Upload PDF

↓

Upload DOC

↓

Upload TXT

↓

Submit
```

## Example

```text
DevFuel-PRD.pdf
```

***

# Use Case 7 - Agent Analysis

## Actor

Orchestrator

## Goal

Relevant agents ko task assign karna.

## Flow

```text
Read Topic

↓

Read Documents

↓

Generate Agent Tasks

↓

Send to Agents
```

***

# Use Case 8 - Collect Responses

## Actor

Orchestrator

## Goal

Sabhi agents ke responses collect karna.

## Flow

```text
Architect Response

↓

Developer Response

↓

QA Response

↓

Store Responses
```

***

# Use Case 9 - Generate Final Report

## Actor

Orchestrator

## Goal

Discussion ka final decision dena.

## Output

```text
Executive Summary

Recommendations

Risks

Action Items
```

***

# Use Case 10 - View Discussion History

## Actor

User

## Goal

Purani discussions dekhna.

## Flow

```text
Open History

↓

Select Discussion

↓

View Agent Responses
```

***

# Use Case 11 - Create Multiple Teams

## Actor

User

## Goal

Different purposes ke liye alag teams rakhna.

## Example

```text
Engineering Council

RCA Investigation Team

Product Review Team

AI Design Team
```

***

# Use Case 12 - Reuse Team

## Actor

User

## Goal

Ek existing team ko multiple discussions me use karna.

## Example

```text
Engineering Council

↓

Discussion 1

↓

Discussion 2

↓

Discussion 3
```

***

# MVP Use Cases

Version 1 me sirf ye required honge:

✅ Create Team

✅ Add Agent

✅ Edit Agent

✅ Start Discussion

✅ Upload Document

✅ Collect Responses

✅ Final Summary

✅ Discussion History

***

# Out Of Scope (Later Versions)

❌ Agent-to-Agent Debate

❌ Multi Round Discussion

❌ Voice Input

❌ Slack Integration

❌ Jira Integration

❌ GitHub Integration

❌ Memory Across Discussions

❌ Auto Agent Creation
