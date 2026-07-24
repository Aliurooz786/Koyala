import { Badge } from '@/components/ui/badge'
import type { DiscussionAgentResult } from '@/types/discussion'
import { formatDateTime } from '@/lib/utils'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { cn } from '@/lib/utils'

interface AgentResponseCardProps {
  result: DiscussionAgentResult
}

export function AgentResponseCard({ result }: AgentResponseCardProps) {
  const failed = result.status === 'FAILED'

  return (
    <Card className={cn('flex h-full flex-col', failed && 'border-destructive/30')}>
      <CardHeader className="space-y-3">
        <div className="flex items-start justify-between gap-3">
          <CardTitle className="text-base">{result.agentName}</CardTitle>
          <Badge
            variant={failed ? 'outline' : 'success'}
            className={cn(failed && 'border-transparent bg-red-100 text-red-800')}
          >
            {result.status}
          </Badge>
        </div>
        <p className="text-xs text-muted-foreground">{formatDateTime(result.createdAt)}</p>
      </CardHeader>
      <CardContent className="flex-1">
        {result.response?.trim() ? (
          <div className="max-h-80 overflow-y-auto whitespace-pre-wrap rounded-md bg-muted/50 p-3 text-sm leading-relaxed text-foreground">
            {result.response}
          </div>
        ) : (
          <p className="text-sm text-muted-foreground">No response content.</p>
        )}
      </CardContent>
    </Card>
  )
}
