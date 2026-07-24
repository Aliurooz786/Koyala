import { useEffect, useMemo, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ArrowLeft, Loader2 } from 'lucide-react'
import { toast } from 'sonner'
import { DiscussionStatusBadge } from '@/features/discussions/components/DiscussionStatusBadge'
import { RunDiscussionButton } from '@/features/discussions/components/RunDiscussionButton'
import {
  useDiscussion,
  useExecuteDiscussion,
} from '@/features/discussions/hooks/useDiscussions'
import { ErrorState, PageHeader } from '@/components/shared/PageStates'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Skeleton } from '@/components/ui/skeleton'
import { getErrorMessage } from '@/lib/api/client'
import { formatDate } from '@/lib/utils'
import { isTerminalDiscussionStatus } from '@/types/discussion'

export function DiscussionDetailPage() {
  const { id } = useParams<{ id: string }>()
  const [runTriggered, setRunTriggered] = useState(false)

  const discussionQuery = useDiscussion(id, { enablePolling: runTriggered })
  const executeMutation = useExecuteDiscussion(id ?? '')

  const discussion = discussionQuery.data

  const hasExecutions = (discussion?.agentResponses?.length ?? 0) > 0

  useEffect(() => {
    if (hasExecutions || (discussion && isTerminalDiscussionStatus(discussion.status))) {
      setRunTriggered(true)
    }
  }, [hasExecutions, discussion])

  const canRun = useMemo(() => {
    if (!discussion) return false
    if (isTerminalDiscussionStatus(discussion.status)) return false
    if (hasExecutions || runTriggered) return false
    return discussion.status === 'CREATED' || discussion.status === 'PROCESSING'
  }, [discussion, hasExecutions, runTriggered])

  const isProcessing =
    discussion?.status === 'PROCESSING' && (runTriggered || hasExecutions)

  async function handleRun() {
    if (!id) return
    try {
      setRunTriggered(true)
      await executeMutation.mutateAsync()
      toast.success('Discussion execution started')
    } catch (error) {
      setRunTriggered(false)
      toast.error(getErrorMessage(error, 'Failed to run discussion'))
    }
  }

  if (discussionQuery.isLoading) {
    return (
      <div className="space-y-6">
        <Skeleton className="h-8 w-56" />
        <Skeleton className="h-4 w-96 max-w-full" />
        <Card>
          <CardHeader>
            <Skeleton className="h-6 w-40" />
          </CardHeader>
          <CardContent className="space-y-3">
            <Skeleton className="h-4 w-full" />
            <Skeleton className="h-4 w-2/3" />
          </CardContent>
        </Card>
      </div>
    )
  }

  if (discussionQuery.isError || !discussion) {
    return (
      <div>
        <Button asChild variant="ghost" className="mb-4">
          <Link to="/discussions">
            <ArrowLeft className="h-4 w-4" />
            Back to Discussions
          </Link>
        </Button>
        <ErrorState
          title="Discussion not found"
          message={getErrorMessage(discussionQuery.error, 'This discussion could not be loaded.')}
          onRetry={() => void discussionQuery.refetch()}
        />
      </div>
    )
  }

  return (
    <div className="space-y-6">
      <div>
        <Button asChild variant="ghost" className="mb-4 -ml-2">
          <Link to="/discussions">
            <ArrowLeft className="h-4 w-4" />
            Back to Discussions
          </Link>
        </Button>

        <PageHeader
          title={discussion.topic}
          description={discussion.teamName ? `Team · ${discussion.teamName}` : undefined}
          actions={
            <div className="flex items-center gap-2">
              <DiscussionStatusBadge status={discussion.status} />
              {canRun ? (
                <RunDiscussionButton
                  loading={executeMutation.isPending}
                  onClick={() => void handleRun()}
                />
              ) : null}
            </div>
          }
        />
      </div>

      {isProcessing ? (
        <div className="flex items-center gap-2 rounded-lg border border-sky-200 bg-sky-50 px-4 py-3 text-sm text-sky-900">
          <Loader2 className="h-4 w-4 animate-spin" />
          Agents are deliberating… status updates every few seconds.
        </div>
      ) : null}

      {discussion.warnings ? (
        <div className="rounded-lg border border-amber-200 bg-amber-50 px-4 py-3 text-sm text-amber-950">
          {discussion.warnings}
        </div>
      ) : null}

      <Card>
        <CardHeader>
          <CardTitle>Discussion details</CardTitle>
          <CardDescription>Lifecycle metadata for this run</CardDescription>
        </CardHeader>
        <CardContent className="space-y-4 text-sm">
          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <p className="text-muted-foreground">Topic</p>
              <p className="font-medium text-foreground">{discussion.topic}</p>
            </div>
            <div>
              <p className="text-muted-foreground">Team</p>
              <p className="font-medium text-foreground">{discussion.teamName || '—'}</p>
            </div>
            <div>
              <p className="text-muted-foreground">Status</p>
              <div className="mt-1">
                <DiscussionStatusBadge status={discussion.status} />
              </div>
            </div>
            <div>
              <p className="text-muted-foreground">Created</p>
              <p className="font-medium text-foreground">{formatDate(discussion.createdAt)}</p>
            </div>
          </div>
          <div>
            <p className="text-muted-foreground">Question</p>
            <p className="mt-1 whitespace-pre-wrap font-medium leading-relaxed text-foreground">
              {discussion.question}
            </p>
          </div>
        </CardContent>
      </Card>

      <Card className="border-dashed">
        <CardHeader>
          <CardTitle className="text-base">Agent responses & summary</CardTitle>
          <CardDescription>Coming in Sprint 4</CardDescription>
        </CardHeader>
        <CardContent className="text-sm text-muted-foreground">
          This sprint tracks discussion lifecycle and execution status only. Response cards and
          summary generation land next.
        </CardContent>
      </Card>
    </div>
  )
}
