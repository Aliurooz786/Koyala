import { useState } from 'react'
import { Plus, Users } from 'lucide-react'
import { PageHeader, EmptyState, ErrorState } from '@/components/shared/PageStates'
import { LoadingStates } from '@/components/shared/LoadingStates'
import { Button } from '@/components/ui/button'
import { CreateTeamDialog } from '@/features/teams/components/CreateTeamDialog'
import { TeamCard } from '@/features/teams/components/TeamCard'
import { useTeams } from '@/features/teams/hooks/useTeams'
import { getErrorMessage } from '@/lib/api/client'

export function TeamsPage() {
  const { data, isLoading, isError, error, refetch, isFetching } = useTeams()
  const [createOpen, setCreateOpen] = useState(false)

  return (
    <div className="mx-auto max-w-6xl">
      <PageHeader
        title="Teams"
        description="Create and manage AI councils that host agents and run discussions."
        actions={
          <Button onClick={() => setCreateOpen(true)}>
            <Plus className="h-4 w-4" />
            Create Team
          </Button>
        }
      />

      {isLoading ? <LoadingStates /> : null}

      {isError ? (
        <ErrorState message={getErrorMessage(error)} onRetry={() => void refetch()} />
      ) : null}

      {!isLoading && !isError && data?.length === 0 ? (
        <EmptyState
          icon={Users}
          title="No teams yet"
          description="Create your first team to begin staffing an AI council."
          actionLabel="Create Team"
          onAction={() => setCreateOpen(true)}
        />
      ) : null}

      {!isLoading && !isError && data && data.length > 0 ? (
        <div className="space-y-3">
          {isFetching ? <p className="text-xs text-muted-foreground">Refreshing…</p> : null}
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
            {data.map((team) => (
              <TeamCard key={team.id} team={team} />
            ))}
          </div>
        </div>
      ) : null}

      <CreateTeamDialog open={createOpen} onOpenChange={setCreateOpen} />
    </div>
  )
}
