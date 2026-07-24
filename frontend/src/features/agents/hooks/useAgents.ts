import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  createAgent,
  deleteAgent,
  fetchAgent,
  fetchAgentsByTeam,
  updateAgent,
} from '@/features/agents/api'
import { queryKeys } from '@/lib/query-keys'
import type { CreateAgentRequest, UpdateAgentRequest } from '@/types/agent'

export function useAgentsByTeam(teamId: string | undefined) {
  return useQuery({
    queryKey: queryKeys.agents(teamId ?? ''),
    queryFn: () => fetchAgentsByTeam(teamId!),
    enabled: Boolean(teamId),
  })
}

export function useAgent(id: string | undefined) {
  return useQuery({
    queryKey: queryKeys.agent(id ?? ''),
    queryFn: () => fetchAgent(id!),
    enabled: Boolean(id),
  })
}

export function useCreateAgent() {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (payload: CreateAgentRequest) => createAgent(payload),
    onSuccess: (agent) => {
      void queryClient.invalidateQueries({ queryKey: queryKeys.agents(agent.teamId) })
      queryClient.setQueryData(queryKeys.agent(agent.id), agent)
    },
  })
}

export function useUpdateAgent(teamId: string) {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: ({ id, payload }: { id: string; payload: UpdateAgentRequest }) =>
      updateAgent(id, payload),
    onSuccess: (agent) => {
      void queryClient.invalidateQueries({ queryKey: queryKeys.agents(teamId) })
      queryClient.setQueryData(queryKeys.agent(agent.id), agent)
    },
  })
}

export function useDeleteAgent(teamId: string) {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (id: string) => deleteAgent(id),
    onSuccess: (_void, id) => {
      void queryClient.invalidateQueries({ queryKey: queryKeys.agents(teamId) })
      queryClient.removeQueries({ queryKey: queryKeys.agent(id) })
    },
  })
}
