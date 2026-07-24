import { Loader2, Sparkles } from 'lucide-react'
import type { DiscussionSummary } from '@/types/discussion'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Separator } from '@/components/ui/separator'
import { formatDateTime } from '@/lib/utils'

interface SummaryPanelProps {
  summary?: DiscussionSummary | null
  canGenerate: boolean
  generating?: boolean
  onGenerate?: () => void
}

function SummarySection({ title, body }: { title: string; body: string }) {
  return (
    <div className="space-y-2">
      <h3 className="text-sm font-semibold tracking-wide text-foreground">{title}</h3>
      <p className="whitespace-pre-wrap text-sm leading-relaxed text-foreground/90">{body}</p>
    </div>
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
      <section className="space-y-4">
        <div className="flex flex-col gap-2 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <h2 className="font-display text-lg font-semibold tracking-tight">Final decision</h2>
            <p className="text-sm text-muted-foreground">
              Lead Architect synthesis of all agent responses
              {summary.createdAt ? ` · ${formatDateTime(summary.createdAt)}` : ''}
            </p>
          </div>
        </div>

        <Card>
          <CardContent className="space-y-6 p-6">
            <SummarySection title="1. Executive Summary" body={summary.summary} />
            <Separator />
            <SummarySection title="2. Recommendations" body={summary.recommendations} />
            <Separator />
            <SummarySection title="3. Risks" body={summary.risks} />
            <Separator />
            <SummarySection title="4. Action Items" body={summary.actionItems} />
          </CardContent>
        </Card>
      </section>
    )
  }

  return (
    <section className="space-y-4">
      <div>
        <h2 className="font-display text-lg font-semibold tracking-tight">Final decision</h2>
        <p className="text-sm text-muted-foreground">Summary appears after generation.</p>
      </div>
      <Card className="border-dashed">
        <CardHeader>
          <CardTitle className="text-base">No summary yet</CardTitle>
          <CardDescription>
            Generate summary to view final recommendation, risks, and action items.
          </CardDescription>
        </CardHeader>
        <CardContent>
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
