import { apiClient } from '@/lib/api/client'
import type { CreateTeamRequest, Team } from '@/lib/api/types'

export async function fetchTeams(): Promise<Team[]> {
  const { data } = await apiClient.get<Team[]>('/api/teams')
  return data
}

export async function fetchTeam(id: string): Promise<Team> {
  const { data } = await apiClient.get<Team>(`/api/teams/${id}`)
  return data
}

export async function createTeam(payload: CreateTeamRequest): Promise<Team> {
  const { data } = await apiClient.post<Team>('/api/teams', payload)
  return data
}
