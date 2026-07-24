import { Badge } from '@/components/ui/badge'
import type { DiscussionStatus } from '@/types/discussion'
import { cn } from '@/lib/utils'

/** CREATED=gray, PROCESSING=blue, COMPLETED=green, WARNINGS=amber, FAILED=red */
const styles: Record<DiscussionStatus, string> = {
  CREATED: 'border-transparent bg-slate-200/80 text-slate-700',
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
    <Badge
      className={cn(
        'px-2.5 py-1 text-[11px] font-semibold tracking-wide',
        styles[status] ?? styles.CREATED,
        className,
      )}
      variant="outline"
    >
      {status.replaceAll('_', ' ')}
    </Badge>
  )
}
