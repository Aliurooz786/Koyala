export type AgentStatus = 'ACTIVE' | 'INACTIVE'

export interface Agent {
  id: string
  teamId: string
  name: string
  description?: string | null
  systemPrompt: string
  status: AgentStatus
  createdAt: string
  updatedAt: string
}

export interface CreateAgentRequest {
  teamId: string
  name: string
  description?: string
  systemPrompt: string
  status?: AgentStatus
}

export interface UpdateAgentRequest {
  name: string
  description?: string
  systemPrompt: string
  status: AgentStatus
}
