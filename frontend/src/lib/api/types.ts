export interface ApiResponse<T> {
  success: boolean
  data: T
  meta?: {
    correlationId?: string
    timestamp?: string
  }
}

export interface ApiErrorBody {
  success: false
  error: {
    code: string
    message: string
    details?: Array<{
      field?: string
      message: string
    }>
  }
  meta?: {
    correlationId?: string
    timestamp?: string
  }
}

export class ApiError extends Error {
  code: string
  status?: number
  details: Array<{ field?: string; message: string }>

  constructor(
    code: string,
    message: string,
    details: Array<{ field?: string; message: string }> = [],
    status?: number,
  ) {
    super(message)
    this.name = 'ApiError'
    this.code = code
    this.details = details
    this.status = status
  }
}

export interface Team {
  id: string
  name: string
  description?: string | null
  createdAt: string
  updatedAt: string
}

export interface CreateTeamRequest {
  name: string
  description?: string
}

export type {
  Discussion,
  DiscussionStatus,
  DiscussionMode,
  DiscussionAgentResult,
  DiscussionSummary,
  StartDiscussionRequest,
  ExecuteDiscussionResponse,
} from '@/types/discussion'

export type { Agent, AgentStatus, CreateAgentRequest, UpdateAgentRequest } from '@/types/agent'
