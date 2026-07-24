import { Badge } from '@/components/ui/badge'
import type { DiscussionStatus } from '@/types/discussion'
import { cn } from '@/lib/utils'

const styles: Record<DiscussionStatus, string> = {
  CREATED: 'border-transparent bg-slate-100 text-slate-700',
  PROCESSING: 'border-transparent bg-sky-100 text-sky-800',
  COMPLETED: 'border-transparent bg-emerald-100 text-emerald-800',
  COMPLETED_WITH_WARNINGS: 'border-transparent bg-amber-100 text-amber-900',
  FAILED: 'border-transparent bg-red-100 text-red-800',
}

interface DiscussionStatusBadgeProps {
  status: DiscussionStatus
  className?: string
}

export function DiscussionStatusBadge({ status, className }: DiscussionStatusBadgeProps) {
  return (
    <Badge className={cn(styles[status] ?? styles.CREATED, className)} variant="outline">
      {status}
    </Badge>
  )
}
