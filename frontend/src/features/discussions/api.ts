import { apiClient } from '@/lib/api/client'
import type {
  Discussion,
  DiscussionSummary,
  ExecuteDiscussionResponse,
  StartDiscussionRequest,
} from '@/types/discussion'

export async function fetchDiscussions(teamId?: string): Promise<Discussion[]> {
  const { data } = await apiClient.get<Discussion[]>('/api/discussions/history', {
    params: teamId ? { teamId } : undefined,
  })
  return data
}

export async function fetchDiscussion(id: string): Promise<Discussion> {
  const { data } = await apiClient.get<Discussion>(`/api/discussions/${id}`)
  return data
}

export async function startDiscussion(payload: StartDiscussionRequest): Promise<Discussion> {
  const { data } = await apiClient.post<Discussion>('/api/discussions/start', payload)
  return data
}

export async function executeDiscussion(discussionId: string): Promise<ExecuteDiscussionResponse> {
  const { data } = await apiClient.post<ExecuteDiscussionResponse>(
    `/api/discussions/${discussionId}/execute`,
  )
  return data
}

export async function generateSummary(discussionId: string): Promise<DiscussionSummary> {
  const { data } = await apiClient.post<DiscussionSummary>(
    `/api/discussions/${discussionId}/summary`,
  )
  return data
}
