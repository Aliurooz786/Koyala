import type { LucideIcon } from 'lucide-react'
import {
  AlertTriangle,
  CheckSquare,
  FileText,
  Lightbulb,
  Loader2,
  Sparkles,
} from 'lucide-react'
import type { DiscussionSummary } from '@/types/discussion'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { formatDateTime, cn } from '@/lib/utils'

interface SummaryPanelProps {
  summary?: DiscussionSummary | null
  canGenerate: boolean
  generating?: boolean
  onGenerate?: () => void
}

interface SummaryBlockProps {
  title: string
  body: string
  icon: LucideIcon
  accent: string
}

function SummaryBlock({ title, body, icon: Icon, accent }: SummaryBlockProps) {
  return (
    <Card className="overflow-hidden border-border/80 shadow-sm">
      <CardHeader className={cn('space-y-0 border-b border-border/50 pb-3', accent)}>
        <div className="flex items-center gap-2.5">
          <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-card/80">
            <Icon className="h-4 w-4" />
          </div>
          <CardTitle className="text-sm font-semibold tracking-wide">{title}</CardTitle>
        </div>
      </CardHeader>
      <CardContent className="pt-4">
        <p className="whitespace-pre-wrap text-sm leading-relaxed text-foreground/90">{body}</p>
      </CardContent>
    </Card>
  )
}

export function SummaryPanel({
  summary,
  canGenerate,
  generating,
  onGenerate,
}: SummaryPanelProps) {
  if (summary) {
    return (
      <section className="space-y-5">
        <div>
          <p className="text-xs font-semibold uppercase tracking-[0.14em] text-primary">Decision</p>
          <h2 className="mt-1 font-display text-xl font-semibold tracking-tight">Final summary</h2>
          <p className="mt-1 text-sm text-muted-foreground">
            Lead Architect synthesis of all agent responses
            {summary.createdAt ? ` · ${formatDateTime(summary.createdAt)}` : ''}
          </p>
        </div>

        <div className="grid gap-4 lg:grid-cols-2">
          <div className="lg:col-span-2">
            <SummaryBlock
              title="Executive Summary"
              body={summary.summary}
              icon={FileText}
              accent="bg-teal-50/80"
            />
          </div>
          <SummaryBlock
            title="Recommendations"
            body={summary.recommendations}
            icon={Lightbulb}
            accent="bg-sky-50/80"
          />
          <SummaryBlock
            title="Risks"
            body={summary.risks}
            icon={AlertTriangle}
            accent="bg-amber-50/80"
          />
          <div className="lg:col-span-2">
            <SummaryBlock
              title="Action Items"
              body={summary.actionItems}
              icon={CheckSquare}
              accent="bg-emerald-50/80"
            />
          </div>
        </div>
      </section>
    )
  }

  return (
    <section className="space-y-5">
      <div>
        <p className="text-xs font-semibold uppercase tracking-[0.14em] text-primary">Decision</p>
        <h2 className="mt-1 font-display text-xl font-semibold tracking-tight">Final summary</h2>
        <p className="mt-1 text-sm text-muted-foreground">Summary appears after generation.</p>
      </div>
      <Card className="border-dashed border-border/80 bg-card/70">
        <CardHeader className="items-center text-center sm:items-start sm:text-left">
          <div className="mb-2 flex h-12 w-12 items-center justify-center rounded-2xl bg-accent text-accent-foreground">
            <Sparkles className="h-5 w-5" />
          </div>
          <CardTitle className="text-base">No summary yet</CardTitle>
          <CardDescription>
            Generate a summary to view the executive recommendation, risks, and action items.
          </CardDescription>
        </CardHeader>
        <CardContent className="flex justify-center sm:justify-start">
          {canGenerate && onGenerate ? (
            <Button onClick={onGenerate} disabled={generating}>
              {generating ? (
                <Loader2 className="h-4 w-4 animate-spin" />
              ) : (
                <Sparkles className="h-4 w-4" />
              )}
              {generating ? 'Generating…' : 'Generate Summary'}
            </Button>
          ) : (
            <p className="text-sm text-muted-foreground">
              Complete the discussion with successful agent responses before generating a summary.
            </p>
          )}
        </CardContent>
      </Card>
    </section>
  )
}
