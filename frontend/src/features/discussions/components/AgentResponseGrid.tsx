import { MessagesSquare } from 'lucide-react'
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
      <section className="space-y-5">
        <div>
          <p className="text-xs font-semibold uppercase tracking-[0.14em] text-primary">Council</p>
          <h2 className="mt-1 font-display text-xl font-semibold tracking-tight">Agent responses</h2>
          <p className="mt-1 text-sm text-muted-foreground">Waiting for agent execution…</p>
        </div>
        <div className="grid gap-4 md:grid-cols-2">
          {Array.from({ length: 4 }).map((_, index) => (
            <Card key={index} className="overflow-hidden">
              <CardHeader className="border-b border-border/60 bg-muted/30">
                <div className="flex items-center gap-3">
                  <Skeleton className="h-10 w-10 rounded-xl" />
                  <div className="space-y-2">
                    <Skeleton className="h-4 w-28" />
                    <Skeleton className="h-3 w-20" />
                  </div>
                </div>
              </CardHeader>
              <CardContent className="space-y-2 pt-4">
                <Skeleton className="h-4 w-full" />
                <Skeleton className="h-4 w-5/6" />
                <Skeleton className="h-4 w-2/3" />
                <Skeleton className="h-4 w-4/5" />
              </CardContent>
            </Card>
          ))}
        </div>
      </section>
    )
  }

  if (list.length === 0) {
    return (
      <section className="space-y-5">
        <div>
          <p className="text-xs font-semibold uppercase tracking-[0.14em] text-primary">Council</p>
          <h2 className="mt-1 font-display text-xl font-semibold tracking-tight">Agent responses</h2>
          <p className="mt-1 text-sm text-muted-foreground">
            Council outputs appear here after execution.
          </p>
        </div>
        <EmptyState
          icon={MessagesSquare}
          title="No responses yet"
          description="Run the discussion so Architect, Backend Engineer, QA Engineer, and Critic can respond."
        />
      </section>
    )
  }

  const ordered = [...list].sort((a, b) => a.agentName.localeCompare(b.agentName))

  return (
    <section className="space-y-5">
      <div className="flex flex-col gap-1 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <p className="text-xs font-semibold uppercase tracking-[0.14em] text-primary">Council</p>
          <h2 className="mt-1 font-display text-xl font-semibold tracking-tight">Agent responses</h2>
          <p className="mt-1 text-sm text-muted-foreground">
            {ordered.length} agent{ordered.length === 1 ? '' : 's'} responded independently
          </p>
        </div>
      </div>
      <div className="grid gap-4 md:grid-cols-2">
        {ordered.map((result) => (
          <AgentResponseCard key={`${result.agentId}-${result.createdAt}`} result={result} />
        ))}
      </div>
    </section>
  )
}
