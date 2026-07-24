import { AgentResponseCard } from '@/features/discussions/components/AgentResponseCard'
import type { DiscussionAgentResult } from '@/types/discussion'
import { EmptyState } from '@/components/shared/PageStates'
import { Skeleton } from '@/components/ui/skeleton'
import { Card, CardContent, CardHeader } from '@/components/ui/card'

interface AgentResponseGridProps {
  responses?: DiscussionAgentResult[]
  isProcessing?: boolean
}

export function AgentResponseGrid({ responses, isProcessing }: AgentResponseGridProps) {
  const list = responses ?? []

  if (isProcessing && list.length === 0) {
    return (
      <section className="space-y-4">
        <div>
          <h2 className="font-display text-lg font-semibold tracking-tight">Agent responses</h2>
          <p className="text-sm text-muted-foreground">Waiting for agent execution…</p>
        </div>
        <div className="grid gap-4 md:grid-cols-2">
          {Array.from({ length: 4 }).map((_, index) => (
            <Card key={index}>
              <CardHeader>
                <Skeleton className="h-5 w-32" />
                <Skeleton className="h-3 w-24" />
              </CardHeader>
              <CardContent className="space-y-2">
                <Skeleton className="h-4 w-full" />
                <Skeleton className="h-4 w-5/6" />
                <Skeleton className="h-4 w-2/3" />
              </CardContent>
            </Card>
          ))}
        </div>
      </section>
    )
  }

  if (list.length === 0) {
    return (
      <section className="space-y-4">
        <div>
          <h2 className="font-display text-lg font-semibold tracking-tight">Agent responses</h2>
          <p className="text-sm text-muted-foreground">Council outputs appear here after execution.</p>
        </div>
        <EmptyState
          title="No responses yet"
          description="Waiting for agent execution… Run the discussion to collect Architect, Backend, QA, and Critic answers."
        />
      </section>
    )
  }

  const ordered = [...list].sort((a, b) => a.agentName.localeCompare(b.agentName))

  return (
    <section className="space-y-4">
      <div>
        <h2 className="font-display text-lg font-semibold tracking-tight">Agent responses</h2>
        <p className="text-sm text-muted-foreground">
          {ordered.length} agent{ordered.length === 1 ? '' : 's'} responded
        </p>
      </div>
      <div className="grid gap-4 md:grid-cols-2">
        {ordered.map((result) => (
          <AgentResponseCard key={`${result.agentId}-${result.createdAt}`} result={result} />
        ))}
      </div>
    </section>
  )
}
