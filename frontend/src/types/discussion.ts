export type DiscussionStatus =
  | 'CREATED'
  | 'PROCESSING'
  | 'COMPLETED'
  | 'COMPLETED_WITH_WARNINGS'
  | 'FAILED'

export type DiscussionMode = 'INDEPENDENT'

export type AgentExecutionStatus = 'SUCCESS' | 'FAILED'

export interface DiscussionAgentResult {
  agentId: string
  agentName: string
  status: AgentExecutionStatus
  response?: string | null
  createdAt: string
}

export interface DiscussionSummary {
  discussionId: string
  summary: string
  recommendations: string
  risks: string
  actionItems: string
  createdAt?: string
}

export interface Discussion {
  id: string
  teamId: string
  teamName?: string
  topic: string
  question: string
  discussionMode?: DiscussionMode
  status: DiscussionStatus
  warnings?: string | null
  createdAt: string
  updatedAt: string
  agentResponses?: DiscussionAgentResult[]
  summary?: DiscussionSummary | null
}

export interface StartDiscussionRequest {
  teamId: string
  topic: string
  question: string
  discussionMode?: DiscussionMode
}

export interface ExecuteDiscussionResponse {
  discussionId: string
  status: DiscussionStatus
}

export const TERMINAL_DISCUSSION_STATUSES: DiscussionStatus[] = [
  'COMPLETED',
  'COMPLETED_WITH_WARNINGS',
  'FAILED',
]

export function isTerminalDiscussionStatus(status: DiscussionStatus): boolean {
  return TERMINAL_DISCUSSION_STATUSES.includes(status)
}

export function isDiscussionCompleteForSummary(status: DiscussionStatus): boolean {
  return status === 'COMPLETED' || status === 'COMPLETED_WITH_WARNINGS'
}
