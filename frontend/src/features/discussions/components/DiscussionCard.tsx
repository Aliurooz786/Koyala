import { Link } from 'react-router-dom'
import { ArrowRight, MessagesSquare } from 'lucide-react'
import type { Discussion } from '@/types/discussion'
import { DiscussionStatusBadge } from '@/features/discussions/components/DiscussionStatusBadge'
import { formatDate } from '@/lib/utils'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'

interface DiscussionCardProps {
  discussion: Discussion
}

export function DiscussionCard({ discussion }: DiscussionCardProps) {
  return (
    <Link to={`/discussions/${discussion.id}`} className="group block h-full">
      <Card className="h-full transition-all duration-200 hover:-translate-y-0.5 hover:border-primary/30 hover:shadow-md">
        <CardHeader>
          <div className="flex items-start justify-between gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-accent text-accent-foreground">
              <MessagesSquare className="h-5 w-5" />
            </div>
            <DiscussionStatusBadge status={discussion.status} />
          </div>
          <CardTitle className="mt-3 line-clamp-2 group-hover:text-primary">
            {discussion.topic}
          </CardTitle>
          <CardDescription className="line-clamp-1">
            {discussion.teamName?.trim() || 'Unknown team'}
          </CardDescription>
        </CardHeader>
        <CardContent className="flex items-center justify-between text-sm text-muted-foreground">
          <span>Created {formatDate(discussion.createdAt)}</span>
          <ArrowRight className="h-4 w-4 opacity-0 transition-opacity group-hover:opacity-100" />
        </CardContent>
      </Card>
    </Link>
  )
}
