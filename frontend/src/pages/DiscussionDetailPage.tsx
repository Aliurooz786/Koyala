import { useEffect, useMemo, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ArrowLeft, Loader2 } from 'lucide-react'
import { toast } from 'sonner'
import { AgentResponseGrid } from '@/features/discussions/components/AgentResponseGrid'
import { DiscussionStatusBadge } from '@/features/discussions/components/DiscussionStatusBadge'
import { RunDiscussionButton } from '@/features/discussions/components/RunDiscussionButton'
import { SummaryPanel } from '@/features/discussions/components/SummaryPanel'
import {
  useDiscussion,
  useExecuteDiscussion,
  useGenerateSummary,
} from '@/features/discussions/hooks/useDiscussions'
import { ErrorState, PageHeader } from '@/components/shared/PageStates'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Skeleton } from '@/components/ui/skeleton'
import { getErrorMessage } from '@/lib/api/client'
import { formatDate } from '@/lib/utils'
import {
  isDiscussionCompleteForSummary,
  isTerminalDiscussionStatus,
} from '@/types/discussion'

export function DiscussionDetailPage() {
  const { id } = useParams<{ id: string }>()
  const [runTriggered, setRunTriggered] = useState(false)

  const discussionQuery = useDiscussion(id, { enablePolling: runTriggered })
  const executeMutation = useExecuteDiscussion(id ?? '')
  const summaryMutation = useGenerateSummary(id ?? '')

  const discussion = discussionQuery.data
  const responses = discussion?.agentResponses ?? []
  const hasExecutions = responses.length > 0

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

  const canGenerateSummary = useMemo(() => {
    if (!discussion) return false
    if (discussion.summary) return false
    if (!isDiscussionCompleteForSummary(discussion.status)) return false
    return responses.some((r) => r.status === 'SUCCESS' && Boolean(r.response?.trim()))
  }, [discussion, responses])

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

  async function handleGenerateSummary() {
    if (!id) return
    try {
      await summaryMutation.mutateAsync()
      toast.success('Summary generated')
    } catch (error) {
      toast.error(getErrorMessage(error, 'Failed to generate summary'))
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
    <div className="space-y-8">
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
            <div className="flex flex-wrap items-center gap-2">
              <DiscussionStatusBadge status={discussion.status} />
              {canRun ? (
                <RunDiscussionButton
                  loading={executeMutation.isPending}
                  onClick={() => void handleRun()}
                />
              ) : null}
              {canGenerateSummary ? (
                <Button
                  variant="secondary"
                  disabled={summaryMutation.isPending}
                  onClick={() => void handleGenerateSummary()}
                >
                  {summaryMutation.isPending ? (
                    <Loader2 className="h-4 w-4 animate-spin" />
                  ) : null}
                  Generate Summary
                </Button>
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

      {/* Top: Discussion header metadata */}
      <Card>
        <CardHeader>
          <CardTitle>Discussion</CardTitle>
          <CardDescription>Topic, team, status, and question</CardDescription>
        </CardHeader>
        <CardContent className="space-y-4 text-sm">
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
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

      {/* Middle: Agent responses */}
      <AgentResponseGrid responses={responses} isProcessing={isProcessing} />

      {/* Bottom: Summary */}
      <SummaryPanel
        summary={discussion.summary}
        canGenerate={canGenerateSummary}
        generating={summaryMutation.isPending}
        onGenerate={() => void handleGenerateSummary()}
      />
    </div>
  )
}
