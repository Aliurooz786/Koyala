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
        description="Configure AI teams and staff agents. Discussions come in the next sprint."
        actions={
          <div className="flex gap-2">
            <Button asChild variant="outline">
              <Link to="/agents">Manage Agents</Link>
            </Button>
            <Button asChild>
              <Link to="/teams">Manage Teams</Link>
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
                'Start a Discussion (Sprint 3)',
                'Review responses & summary (Sprint 4)',
              ].map((step, index) => (
                <li key={step} className="flex items-center gap-3">
                  <span className="flex h-7 w-7 items-center justify-center rounded-full bg-secondary text-xs font-semibold text-secondary-foreground">
                    {index + 1}
                  </span>
                  <span className={index <= 1 ? 'font-medium text-foreground' : 'text-muted-foreground'}>
                    {step}
                  </span>
                </li>
              ))}
            </ol>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Sprint 2 scope</CardTitle>
            <CardDescription>Teams + Agent management.</CardDescription>
          </CardHeader>
          <CardContent className="space-y-3 text-sm text-muted-foreground">
            <p>Available now: Dashboard, Teams, Agents (list/create/edit/delete on team detail).</p>
            <p>Coming next: Discussions, multi-agent execution, and Summary.</p>
            <Button asChild variant="outline">
              <Link to="/agents">Go to Agents</Link>
            </Button>
          </CardContent>
        </Card>
      </section>
    </div>
  )
}
