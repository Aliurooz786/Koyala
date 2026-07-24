import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { createTeam, fetchTeam, fetchTeams } from '@/features/teams/api'
import { queryKeys } from '@/lib/query-keys'
import type { CreateTeamRequest } from '@/lib/api/types'

export function useTeams() {
  return useQuery({
    queryKey: queryKeys.teams,
    queryFn: fetchTeams,
  })
}

export function useTeam(id: string | undefined) {
  return useQuery({
    queryKey: queryKeys.team(id ?? ''),
    queryFn: () => fetchTeam(id!),
    enabled: Boolean(id),
  })
}

export function useCreateTeam() {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (payload: CreateTeamRequest) => createTeam(payload),
    onSuccess: (team) => {
      void queryClient.invalidateQueries({ queryKey: queryKeys.teams })
      queryClient.setQueryData(queryKeys.team(team.id), team)
    },
  })
}
