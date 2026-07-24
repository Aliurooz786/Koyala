import { apiClient } from '@/lib/api/client'
import type { Agent, CreateAgentRequest, UpdateAgentRequest } from '@/types/agent'

export async function fetchAgentsByTeam(teamId: string): Promise<Agent[]> {
  const { data } = await apiClient.get<Agent[]>(`/api/teams/${teamId}/agents`)
  return data
}

export async function fetchAgent(id: string): Promise<Agent> {
  const { data } = await apiClient.get<Agent>(`/api/agents/${id}`)
  return data
}

export async function createAgent(payload: CreateAgentRequest): Promise<Agent> {
  const { data } = await apiClient.post<Agent>('/api/agents', payload)
  return data
}

export async function updateAgent(id: string, payload: UpdateAgentRequest): Promise<Agent> {
  const { data } = await apiClient.put<Agent>(`/api/agents/${id}`, payload)
  return data
}

export async function deleteAgent(id: string): Promise<void> {
  await apiClient.delete(`/api/agents/${id}`)
}
