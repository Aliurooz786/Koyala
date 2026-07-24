import { Pencil, Trash2 } from 'lucide-react'
import type { Agent } from '@/types/agent'
import { StatusBadge } from '@/components/shared/StatusBadge'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { cn } from '@/lib/utils'

interface AgentCardProps {
  agent: Agent
  onEdit: (agent: Agent) => void
  onDelete: (agent: Agent) => void
}

export function AgentCard({ agent, onEdit, onDelete }: AgentCardProps) {
  const inactive = agent.status === 'INACTIVE'

  return (
    <Card className={cn('h-full', inactive && 'opacity-75')}>
      <CardHeader className="space-y-3">
        <div className="flex items-start justify-between gap-3">
          <CardTitle className="text-base">{agent.name}</CardTitle>
          <StatusBadge status={agent.status} />
        </div>
        <CardDescription className="line-clamp-2 min-h-10">
          {agent.description?.trim() || 'No description provided.'}
        </CardDescription>
      </CardHeader>
      <CardContent className="space-y-4">
        <div>
          <p className="mb-1 text-xs font-medium uppercase tracking-wide text-muted-foreground">
            System prompt
          </p>
          <p className="line-clamp-3 rounded-md bg-muted/60 p-3 text-xs leading-relaxed text-foreground/90">
            {agent.systemPrompt}
          </p>
        </div>
        <div className="flex items-center gap-2">
          <Button type="button" variant="outline" size="sm" onClick={() => onEdit(agent)}>
            <Pencil className="h-3.5 w-3.5" />
            Edit
          </Button>
          <Button
            type="button"
            variant="outline"
            size="sm"
            className="text-destructive hover:bg-destructive/10 hover:text-destructive"
            onClick={() => onDelete(agent)}
          >
            <Trash2 className="h-3.5 w-3.5" />
            Delete
          </Button>
        </div>
      </CardContent>
    </Card>
  )
}
