import { Link, useNavigate } from 'react-router-dom'
import { MessagesSquare, Plus } from 'lucide-react'
import { DiscussionCard } from '@/features/discussions/components/DiscussionCard'
import { useDiscussions } from '@/features/discussions/hooks/useDiscussions'
import { EmptyState, ErrorState, PageHeader } from '@/components/shared/PageStates'
import { LoadingStates } from '@/components/shared/LoadingStates'
import { Button } from '@/components/ui/button'
import { getErrorMessage } from '@/lib/api/client'

export function DiscussionsPage() {
  const navigate = useNavigate()
  const { data, isLoading, isError, error, refetch, isFetching } = useDiscussions()

  return (
    <div className="mx-auto max-w-6xl">
      <PageHeader
        title="Discussions"
        description="Start and track multi-agent discussions for your teams."
        actions={
          <Button asChild>
            <Link to="/discussions/new">
              <Plus className="h-4 w-4" />
              New Discussion
            </Link>
          </Button>
        }
      />

      {isLoading ? <LoadingStates /> : null}

      {isError ? (
        <ErrorState message={getErrorMessage(error)} onRetry={() => void refetch()} />
      ) : null}

      {!isLoading && !isError && data?.length === 0 ? (
        <EmptyState
          icon={MessagesSquare}
          title="No discussions yet"
          description="Create a discussion to run your AI council against a question."
          actionLabel="New Discussion"
          onAction={() => navigate('/discussions/new')}
        />
      ) : null}

      {!isLoading && !isError && data && data.length > 0 ? (
        <div className="space-y-3">
          {isFetching ? <p className="text-xs text-muted-foreground">Refreshing…</p> : null}
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
            {data.map((discussion) => (
              <DiscussionCard key={discussion.id} discussion={discussion} />
            ))}
          </div>
        </div>
      ) : null}
    </div>
  )
}
