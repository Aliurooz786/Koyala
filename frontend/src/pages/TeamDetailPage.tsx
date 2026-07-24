import { Link, useParams } from 'react-router-dom'
import { ArrowLeft } from 'lucide-react'
import { TeamAgentsPanel } from '@/features/agents/components/TeamAgentsPanel'
import { PageHeader, ErrorState } from '@/components/shared/PageStates'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Skeleton } from '@/components/ui/skeleton'
import { useTeam } from '@/features/teams/hooks/useTeams'
import { getErrorMessage } from '@/lib/api/client'
import { formatDate } from '@/lib/utils'

export function TeamDetailPage() {
  const { id } = useParams<{ id: string }>()
  const { data: team, isLoading, isError, error, refetch } = useTeam(id)

  if (isLoading) {
    return (
      <div className="space-y-6">
        <Skeleton className="h-8 w-48" />
        <Skeleton className="h-4 w-96 max-w-full" />
        <Card>
          <CardHeader>
            <Skeleton className="h-6 w-40" />
            <Skeleton className="h-4 w-full" />
          </CardHeader>
          <CardContent className="space-y-3">
            <Skeleton className="h-4 w-56" />
            <Skeleton className="h-4 w-44" />
          </CardContent>
        </Card>
      </div>
    )
  }

  if (isError || !team) {
    return (
      <div>
        <Button asChild variant="ghost" className="mb-4">
          <Link to="/teams">
            <ArrowLeft className="h-4 w-4" />
            Back to Teams
          </Link>
        </Button>
        <ErrorState
          title="Team not found"
          message={getErrorMessage(error, 'This team could not be loaded.')}
          onRetry={() => void refetch()}
        />
      </div>
    )
  }

  return (
    <div className="space-y-8">
      <div>
        <Button asChild variant="ghost" className="mb-4 -ml-2">
          <Link to="/teams">
            <ArrowLeft className="h-4 w-4" />
            Back to Teams
          </Link>
        </Button>

        <PageHeader
          title={team.name}
          description={team.description?.trim() || 'No description provided.'}
          actions={<Badge variant="secondary">Active team</Badge>}
        />

        <Card>
          <CardHeader>
            <CardTitle>Team information</CardTitle>
            <CardDescription>Core team metadata</CardDescription>
          </CardHeader>
          <CardContent className="space-y-4 text-sm">
            <div className="grid gap-4 sm:grid-cols-2">
              <div>
                <p className="text-muted-foreground">Name</p>
                <p className="font-medium text-foreground">{team.name}</p>
              </div>
              <div>
                <p className="text-muted-foreground">Created</p>
                <p className="font-medium text-foreground">{formatDate(team.createdAt)}</p>
              </div>
            </div>
            <div>
              <p className="text-muted-foreground">Description</p>
              <p className="font-medium text-foreground">{team.description?.trim() || '—'}</p>
            </div>
            <div>
              <p className="text-muted-foreground">Team ID</p>
              <p className="break-all font-mono text-xs text-foreground">{team.id}</p>
            </div>
          </CardContent>
        </Card>
      </div>

      <TeamAgentsPanel teamId={team.id} teamName={team.name} />
    </div>
  )
}
