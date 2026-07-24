import { Link } from 'react-router-dom'
import { ArrowRight, Users } from 'lucide-react'
import type { Team } from '@/lib/api/types'
import { formatDate } from '@/lib/utils'
import { Badge } from '@/components/ui/badge'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'

interface TeamCardProps {
  team: Team
}

export function TeamCard({ team }: TeamCardProps) {
  return (
    <Link to={`/teams/${team.id}`} className="group block h-full">
      <Card className="h-full transition-all duration-200 hover:-translate-y-0.5 hover:border-primary/30 hover:shadow-md">
        <CardHeader>
          <div className="flex items-start justify-between gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-accent text-accent-foreground">
              <Users className="h-5 w-5" />
            </div>
            <Badge variant="secondary">Team</Badge>
          </div>
          <CardTitle className="mt-3 group-hover:text-primary">{team.name}</CardTitle>
          <CardDescription className="line-clamp-2 min-h-10">
            {team.description?.trim() || 'No description provided.'}
          </CardDescription>
        </CardHeader>
        <CardContent className="flex items-center justify-between text-sm text-muted-foreground">
          <span>Created {formatDate(team.createdAt)}</span>
          <ArrowRight className="h-4 w-4 opacity-0 transition-opacity group-hover:opacity-100" />
        </CardContent>
      </Card>
    </Link>
  )
}
