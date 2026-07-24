import { useEffect, useMemo, useState, type ReactNode } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ArrowLeft, Calendar, Loader2, Users } from 'lucide-react'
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
import { ErrorState } from '@/components/shared/PageStates'
import { Button } from '@/components/ui/button'
import { Card, CardContent } from '@/components/ui/card'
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
      <div className="space-y-8">
        <Skeleton className="h-8 w-40" />
        <div className="space-y-3">
          <Skeleton className="h-10 w-2/3 max-w-xl" />
          <Skeleton className="h-4 w-48" />
        </div>
        <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
          {Array.from({ length: 4 }).map((_, i) => (
            <Skeleton key={i} className="h-20 rounded-xl" />
          ))}
        </div>
        <div className="grid gap-4 md:grid-cols-2">
          <Skeleton className="h-64 rounded-xl" />
          <Skeleton className="h-64 rounded-xl" />
        </div>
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
    <div className="mx-auto max-w-6xl space-y-10">
      <div>
        <Button asChild variant="ghost" className="mb-4 -ml-2 text-muted-foreground">
          <Link to="/discussions">
            <ArrowLeft className="h-4 w-4" />
            Back to Discussions
          </Link>
        </Button>

        <div className="flex flex-col gap-5 border-b border-border/70 pb-6 lg:flex-row lg:items-start lg:justify-between">
          <div className="min-w-0 space-y-3">
            <p className="text-xs font-semibold uppercase tracking-[0.14em] text-primary">
              Discussion results
            </p>
            <h1 className="font-display text-2xl font-semibold tracking-tight text-foreground md:text-3xl">
              {discussion.topic}
            </h1>
            <p className="max-w-3xl text-sm leading-relaxed text-muted-foreground md:text-[15px]">
              {discussion.question}
            </p>
          </div>
          <div className="flex shrink-0 flex-wrap items-center gap-2">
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
        </div>
      </div>

      {isProcessing ? (
        <div className="flex items-center gap-2 rounded-xl border border-sky-200 bg-sky-50 px-4 py-3 text-sm text-sky-900">
          <Loader2 className="h-4 w-4 animate-spin" />
          Agents are deliberating… status updates every few seconds.
        </div>
      ) : null}

      {discussion.warnings ? (
        <div className="rounded-xl border border-amber-200 bg-amber-50 px-4 py-3 text-sm text-amber-950">
          {discussion.warnings}
        </div>
      ) : null}

      {/* Top meta strip */}
      <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
        <MetaTile label="Topic" value={discussion.topic} />
        <MetaTile
          label="Team"
          value={discussion.teamName || '—'}
          icon={<Users className="h-3.5 w-3.5" />}
        />
        <MetaTile
          label="Status"
          value={<DiscussionStatusBadge status={discussion.status} />}
        />
        <MetaTile
          label="Created"
          value={formatDate(discussion.createdAt)}
          icon={<Calendar className="h-3.5 w-3.5" />}
        />
      </div>

      {/* Middle: responses */}
      <AgentResponseGrid responses={responses} isProcessing={isProcessing} />

      {/* Bottom: summary */}
      <div className="border-t border-border/70 pt-10">
        <SummaryPanel
          summary={discussion.summary}
          canGenerate={canGenerateSummary}
          generating={summaryMutation.isPending}
          onGenerate={() => void handleGenerateSummary()}
        />
      </div>
    </div>
  )
}

function MetaTile({
  label,
  value,
  icon,
}: {
  label: string
  value: ReactNode
  icon?: ReactNode
}) {
  return (
    <Card className="border-border/70 shadow-sm">
      <CardContent className="space-y-1.5 p-4">
        <p className="flex items-center gap-1.5 text-xs font-medium uppercase tracking-wide text-muted-foreground">
          {icon}
          {label}
        </p>
        <div className="text-sm font-semibold text-foreground [&_*]:font-semibold">
          {typeof value === 'string' ? <p className="line-clamp-2">{value}</p> : value}
        </div>
      </CardContent>
    </Card>
  )
}
