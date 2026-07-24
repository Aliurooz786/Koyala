import { Badge } from '@/components/ui/badge'
import type { AgentStatus } from '@/types/agent'
import { cn } from '@/lib/utils'

interface StatusBadgeProps {
  status: AgentStatus
  className?: string
}

export function StatusBadge({ status, className }: StatusBadgeProps) {
  const isActive = status === 'ACTIVE'
  return (
    <Badge
      variant={isActive ? 'success' : 'muted'}
      className={cn(className)}
    >
      {status}
    </Badge>
  )
}
