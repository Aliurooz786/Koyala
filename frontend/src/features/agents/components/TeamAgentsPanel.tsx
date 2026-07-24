import { useState } from 'react'
import { Plus } from 'lucide-react'
import { AgentCard } from '@/features/agents/components/AgentCard'
import { AgentFormDialog } from '@/features/agents/components/AgentFormDialog'
import { DeleteAgentDialog } from '@/features/agents/components/DeleteAgentDialog'
import { useAgentsByTeam } from '@/features/agents/hooks/useAgents'
import { EmptyState, ErrorState } from '@/components/shared/PageStates'
import { TeamCardSkeleton } from '@/components/shared/LoadingStates'
import { Button } from '@/components/ui/button'
import { getErrorMessage } from '@/lib/api/client'
import type { Agent } from '@/types/agent'

interface TeamAgentsPanelProps {
  teamId: string
  teamName?: string
}

export function TeamAgentsPanel({ teamId }: TeamAgentsPanelProps) {
  const { data, isLoading, isError, error, refetch, isFetching } = useAgentsByTeam(teamId)
  const [formOpen, setFormOpen] = useState(false)
  const [editing, setEditing] = useState<Agent | null>(null)
  const [deleting, setDeleting] = useState<Agent | null>(null)

  function openCreate() {
    setEditing(null)
    setFormOpen(true)
  }

  function openEdit(agent: Agent) {
    setEditing(agent)
    setFormOpen(true)
  }

  return (
    <section className="space-y-4">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="font-display text-lg font-semibold tracking-tight">Agents</h2>
          <p className="text-sm text-muted-foreground">
            Council members for this team. Staff at least a few roles before discussions.
          </p>
        </div>
        <Button onClick={openCreate}>
          <Plus className="h-4 w-4" />
          Create Agent
        </Button>
      </div>

      {isLoading ? (
        <div className="grid gap-4 sm:grid-cols-2">
          <TeamCardSkeleton />
          <TeamCardSkeleton />
        </div>
      ) : null}

      {isError ? (
        <ErrorState message={getErrorMessage(error)} onRetry={() => void refetch()} />
      ) : null}

      {!isLoading && !isError && data?.length === 0 ? (
        <EmptyState
          title="No agents yet"
          description="Create Architect, Backend Engineer, QA Engineer, and Critic to form a discussion council."
          actionLabel="Create Agent"
          onAction={openCreate}
        />
      ) : null}

      {!isLoading && !isError && data && data.length > 0 ? (
        <div className="space-y-3">
          {isFetching ? <p className="text-xs text-muted-foreground">Refreshing…</p> : null}
          <div className="grid gap-4 sm:grid-cols-2">
            {data.map((agent) => (
              <AgentCard
                key={agent.id}
                agent={agent}
                onEdit={openEdit}
                onDelete={setDeleting}
              />
            ))}
          </div>
        </div>
      ) : null}

      <AgentFormDialog
        open={formOpen}
        onOpenChange={(open) => {
          setFormOpen(open)
          if (!open) setEditing(null)
        }}
        teamId={teamId}
        agent={editing}
      />

      <DeleteAgentDialog
        open={Boolean(deleting)}
        onOpenChange={(open) => {
          if (!open) setDeleting(null)
        }}
        teamId={teamId}
        agent={deleting}
      />
    </section>
  )
}
