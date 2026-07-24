import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  executeDiscussion,
  fetchDiscussion,
  fetchDiscussions,
  generateSummary,
  startDiscussion,
} from '@/features/discussions/api'
import { queryKeys } from '@/lib/query-keys'
import type { Discussion, StartDiscussionRequest } from '@/types/discussion'
import { isTerminalDiscussionStatus } from '@/types/discussion'

export function useDiscussions(teamId?: string) {
  return useQuery({
    queryKey: queryKeys.discussions(teamId),
    queryFn: () => fetchDiscussions(teamId),
  })
}

interface UseDiscussionOptions {
  /** Poll while PROCESSING after execution has been triggered or responses exist */
  enablePolling?: boolean
}

export function useDiscussion(id: string | undefined, options: UseDiscussionOptions = {}) {
  const { enablePolling = false } = options

  return useQuery({
    queryKey: queryKeys.discussion(id ?? ''),
    queryFn: () => fetchDiscussion(id!),
    enabled: Boolean(id),
    refetchInterval: (query) => {
      if (!enablePolling) return false
      const discussion = query.state.data as Discussion | undefined
      if (!discussion) return false
      if (isTerminalDiscussionStatus(discussion.status)) return false
      if (discussion.status === 'PROCESSING') return 2000
      return false
    },
  })
}

export function useCreateDiscussion() {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: (payload: StartDiscussionRequest) => startDiscussion(payload),
    onSuccess: (discussion) => {
      void queryClient.invalidateQueries({ queryKey: ['discussions', 'history'] })
      queryClient.setQueryData(queryKeys.discussion(discussion.id), discussion)
    },
  })
}

export function useExecuteDiscussion(discussionId: string) {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: () => executeDiscussion(discussionId),
    onSuccess: (result) => {
      void queryClient.invalidateQueries({ queryKey: ['discussions', 'history'] })
      queryClient.setQueryData(
        queryKeys.discussion(discussionId),
        (current: Discussion | undefined) =>
          current
            ? { ...current, status: result.status }
            : {
                id: discussionId,
                teamId: '',
                topic: '',
                question: '',
                status: result.status,
                createdAt: new Date().toISOString(),
                updatedAt: new Date().toISOString(),
              },
      )
      void queryClient.invalidateQueries({ queryKey: queryKeys.discussion(discussionId) })
    },
  })
}

export function useGenerateSummary(discussionId: string) {
  const queryClient = useQueryClient()

  return useMutation({
    mutationFn: () => generateSummary(discussionId),
    onSuccess: (summary) => {
      void queryClient.invalidateQueries({ queryKey: ['discussions', 'history'] })
      queryClient.setQueryData(
        queryKeys.discussion(discussionId),
        (current: Discussion | undefined) =>
          current ? { ...current, summary } : current,
      )
      void queryClient.invalidateQueries({ queryKey: queryKeys.discussion(discussionId) })
    },
  })
}
