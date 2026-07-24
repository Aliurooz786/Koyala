import type { LucideIcon } from 'lucide-react'
import { Bot, CheckCircle2, MessagesSquare, Users } from 'lucide-react'
import { Link } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { PageHeader } from '@/components/shared/PageStates'
import { KpiCardSkeleton } from '@/components/shared/LoadingStates'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { useTeams } from '@/features/teams/hooks/useTeams'
import { apiClient } from '@/lib/api/client'
import type { Discussion } from '@/lib/api/types'
import { cn } from '@/lib/utils'

interface KpiCardProps {
  label: string
  value: string
  hint: string
  icon: LucideIcon
  tone?: 'default' | 'accent'
}

function KpiCard({ label, value, hint, icon: Icon, tone = 'default' }: KpiCardProps) {
  return (
    <Card className="overflow-hidden">
      <CardHeader className="flex flex-row items-start justify-between space-y-0 pb-2">
        <CardDescription className="font-medium text-muted-foreground">{label}</CardDescription>
        <div
          className={cn(
            'rounded-lg p-2',
            tone === 'accent' ? 'bg-primary text-primary-foreground' : 'bg-accent text-accent-foreground',
          )}
        >
          <Icon className="h-4 w-4" />
        </div>
      </CardHeader>
      <CardContent>
        <p className="font-display text-3xl font-semibold tracking-tight">{value}</p>
        <p className="mt-1 text-xs text-muted-foreground">{hint}</p>
      </CardContent>
    </Card>
  )
}

async function fetchDiscussionHistory(): Promise<Discussion[]> {
  const { data } = await apiClient.get<Discussion[]>('/api/discussions/history')
  return data
}

export function DashboardPage() {
  const teamsQuery = useTeams()
  const discussionsQuery = useQuery({
    queryKey: ['discussions', 'history'],
    queryFn: fetchDiscussionHistory,
    retry: false,
  })

  const teamsCount = teamsQuery.data?.length
  const discussions = discussionsQuery.data
  const completedCount = discussions?.filter((d) =>
    d.status === 'COMPLETED' || d.status === 'COMPLETED_WITH_WARNINGS',
  ).length

  const loading = teamsQuery.isLoading

  return (
    <div>
      <PageHeader
        title="Dashboard"
        description="Staff AI teams, run multi-agent discussions, and review executive summaries."
        actions={
          <div className="flex flex-wrap gap-2">
            <Button asChild variant="outline">
              <Link to="/discussions">View Discussions</Link>
            </Button>
            <Button asChild>
              <Link to="/discussions/new">New Discussion</Link>
            </Button>
          </div>
        }
      />

      <section className="mb-8 grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {loading ? (
          <>
            <KpiCardSkeleton />
            <KpiCardSkeleton />
            <KpiCardSkeleton />
            <KpiCardSkeleton />
          </>
        ) : (
          <>
            <KpiCard
              label="Total Teams"
              value={teamsCount !== undefined ? String(teamsCount) : '—'}
              hint={teamsQuery.isError ? 'API unavailable · placeholder' : 'From /api/teams'}
              icon={Users}
              tone="accent"
            />
            <KpiCard
              label="Total Agents"
              value="—"
              hint="Open a team to manage agents · Sprint 2"
              icon={Bot}
            />
            <KpiCard
              label="Total Discussions"
              value={discussions ? String(discussions.length) : '—'}
              hint={
                discussionsQuery.isError
                  ? 'API unavailable · placeholder'
                  : discussions
                    ? 'From /api/discussions/history'
                    : 'Placeholder'
              }
              icon={MessagesSquare}
            />
            <KpiCard
              label="Completed Discussions"
              value={completedCount !== undefined ? String(completedCount) : '—'}
              hint={
                discussionsQuery.isError
                  ? 'API unavailable · placeholder'
                  : 'Completed + completed with warnings'
              }
              icon={CheckCircle2}
            />
          </>
        )}
      </section>

      <section className="grid gap-4 lg:grid-cols-2">
        <Card>
          <CardHeader>
            <CardTitle>Product journey</CardTitle>
            <CardDescription>Koyala is an AI team discussion platform — not a chatbot.</CardDescription>
          </CardHeader>
          <CardContent>
            <ol className="space-y-3 text-sm">
              {[
                'Create a Team',
                'Add Agents',
                'Start a Discussion',
                'Review responses & summary',
              ].map((step, index) => (
                <li key={step} className="flex items-center gap-3">
                  <span className="flex h-7 w-7 items-center justify-center rounded-full bg-secondary text-xs font-semibold text-secondary-foreground">
                    {index + 1}
                  </span>
                  <span className="font-medium text-foreground">{step}</span>
                </li>
              ))}
            </ol>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>MVP ready</CardTitle>
            <CardDescription>Full journey from teams to executive summary.</CardDescription>
          </CardHeader>
          <CardContent className="space-y-3 text-sm text-muted-foreground">
            <p>Dashboard, Teams, Agents, Discussions, Results, and Summary are available.</p>
            <p>Open a completed discussion to review the council’s decision artifact.</p>
            <Button asChild variant="outline">
              <Link to="/discussions">Go to Discussions</Link>
            </Button>
          </CardContent>
        </Card>
      </section>
    </div>
  )
}
