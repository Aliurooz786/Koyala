import { useMemo, useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { Bot, Plus, Users } from 'lucide-react'
import { AgentCard } from '@/features/agents/components/AgentCard'
import { AgentFormDialog } from '@/features/agents/components/AgentFormDialog'
import { DeleteAgentDialog } from '@/features/agents/components/DeleteAgentDialog'
import { useAgentsByTeam } from '@/features/agents/hooks/useAgents'
import { EmptyState, ErrorState, PageHeader } from '@/components/shared/PageStates'
import { LoadingStates } from '@/components/shared/LoadingStates'
import { Button } from '@/components/ui/button'
import { useTeams } from '@/features/teams/hooks/useTeams'
import { getErrorMessage } from '@/lib/api/client'
import type { Agent } from '@/types/agent'
import { cn } from '@/lib/utils'

export function AgentsPage() {
  const navigate = useNavigate()
  const [searchParams, setSearchParams] = useSearchParams()
  const teamsQuery = useTeams()
  const teams = teamsQuery.data ?? []

  const selectedTeamId = searchParams.get('teamId') ?? teams[0]?.id ?? ''
  const agentsQuery = useAgentsByTeam(selectedTeamId || undefined)

  const [formOpen, setFormOpen] = useState(false)
  const [editing, setEditing] = useState<Agent | null>(null)
  const [deleting, setDeleting] = useState<Agent | null>(null)

  const selectedTeam = useMemo(
    () => teams.find((team) => team.id === selectedTeamId),
    [teams, selectedTeamId],
  )

  function setTeamId(teamId: string) {
    setSearchParams(teamId ? { teamId } : {})
  }

  function openCreate() {
    setEditing(null)
    setFormOpen(true)
  }

  if (teamsQuery.isLoading) {
    return (
      <div>
        <PageHeader title="Agents" description="Manage AI council members by team." />
        <LoadingStates />
      </div>
    )
  }

  if (teamsQuery.isError) {
    return (
      <div>
        <PageHeader title="Agents" description="Manage AI council members by team." />
        <ErrorState
          message={getErrorMessage(teamsQuery.error)}
          onRetry={() => void teamsQuery.refetch()}
        />
      </div>
    )
  }

  if (teams.length === 0) {
    return (
      <div>
        <PageHeader title="Agents" description="Manage AI council members by team." />
        <EmptyState
          icon={Users}
          title="Create a team first"
          description="Agents belong to a team. Create a team, then staff it with agents."
          actionLabel="Go to Teams"
          onAction={() => navigate('/teams')}
        />
      </div>
    )
  }

  return (
    <div>
      <PageHeader
        title="Agents"
        description="List, create, edit, and delete agents for a selected team."
        actions={
          <Button onClick={openCreate} disabled={!selectedTeamId}>
            <Plus className="h-4 w-4" />
            Create Agent
          </Button>
        }
      />

      <div className="mb-6 flex flex-col gap-3 sm:flex-row sm:items-end sm:justify-between">
        <div className="space-y-2 sm:w-80">
          <label htmlFor="team-filter" className="text-sm font-medium">
            Team
          </label>
          <select
            id="team-filter"
            value={selectedTeamId}
            onChange={(e) => setTeamId(e.target.value)}
            className={cn(
              'flex h-10 w-full rounded-md border border-input bg-card px-3 py-2 text-sm shadow-sm',
              'focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring',
            )}
          >
            {teams.map((team) => (
              <option key={team.id} value={team.id}>
                {team.name}
              </option>
            ))}
          </select>
        </div>
        {selectedTeam ? (
          <Button asChild variant="outline">
            <Link to={`/teams/${selectedTeam.id}`}>Open team detail</Link>
          </Button>
        ) : null}
      </div>

      {agentsQuery.isLoading ? <LoadingStates /> : null}

      {agentsQuery.isError ? (
        <ErrorState
          message={getErrorMessage(agentsQuery.error)}
          onRetry={() => void agentsQuery.refetch()}
        />
      ) : null}

      {!agentsQuery.isLoading && !agentsQuery.isError && agentsQuery.data?.length === 0 ? (
        <EmptyState
          icon={Bot}
          title="No agents on this team"
          description="Create agents such as Architect, Backend Engineer, QA Engineer, and Critic."
          actionLabel="Create Agent"
          onAction={openCreate}
        />
      ) : null}

      {!agentsQuery.isLoading && !agentsQuery.isError && (agentsQuery.data?.length ?? 0) > 0 ? (
        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
          {agentsQuery.data!.map((agent) => (
            <AgentCard
              key={agent.id}
              agent={agent}
              onEdit={(a) => {
                setEditing(a)
                setFormOpen(true)
              }}
              onDelete={setDeleting}
            />
          ))}
        </div>
      ) : null}

      {selectedTeamId ? (
        <>
          <AgentFormDialog
            open={formOpen}
            onOpenChange={(open) => {
              setFormOpen(open)
              if (!open) setEditing(null)
            }}
            teamId={selectedTeamId}
            agent={editing}
          />
          <DeleteAgentDialog
            open={Boolean(deleting)}
            onOpenChange={(open) => {
              if (!open) setDeleting(null)
            }}
            teamId={selectedTeamId}
            agent={deleting}
          />
        </>
      ) : null}
    </div>
  )
}
