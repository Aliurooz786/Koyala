export type DiscussionStatus =
  | 'CREATED'
  | 'PROCESSING'
  | 'COMPLETED'
  | 'COMPLETED_WITH_WARNINGS'
  | 'FAILED'

export type DiscussionMode = 'INDEPENDENT'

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
  /** Present on GET detail; not rendered in Sprint 3 */
  agentResponses?: unknown[]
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
