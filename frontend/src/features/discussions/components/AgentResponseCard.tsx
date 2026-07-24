import { useMemo, useState } from 'react'
import {
  Bot,
  CheckCircle2,
  ChevronDown,
  ChevronUp,
  Copy,
  Check,
  FlaskConical,
  Gavel,
  Scale,
  Server,
  XCircle,
} from 'lucide-react'
import { toast } from 'sonner'
import type { DiscussionAgentResult } from '@/types/discussion'
import { formatDateTime, cn } from '@/lib/utils'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'

interface AgentResponseCardProps {
  result: DiscussionAgentResult
}

function agentIcon(name: string) {
  const key = name.toLowerCase()
  if (key.includes('architect')) return Scale
  if (key.includes('backend')) return Server
  if (key.includes('qa') || key.includes('quality')) return FlaskConical
  if (key.includes('critic')) return Gavel
  return Bot
}

const COLLAPSE_AT = 480

export function AgentResponseCard({ result }: AgentResponseCardProps) {
  const failed = result.status === 'FAILED'
  const Icon = agentIcon(result.agentName)
  const text = result.response?.trim() ?? ''
  const long = text.length > COLLAPSE_AT
  const [expanded, setExpanded] = useState(false)
  const [copied, setCopied] = useState(false)

  const displayText = useMemo(() => {
    if (!long || expanded) return text
    return `${text.slice(0, COLLAPSE_AT).trimEnd()}…`
  }, [text, long, expanded])

  async function handleCopy() {
    if (!text) return
    try {
      await navigator.clipboard.writeText(text)
      setCopied(true)
      toast.success('Response copied')
      window.setTimeout(() => setCopied(false), 1500)
    } catch {
      toast.error('Could not copy response')
    }
  }

  return (
    <Card
      className={cn(
        'flex h-full flex-col overflow-hidden border-border/80 shadow-sm transition-shadow hover:shadow-md',
        failed && 'border-destructive/25',
      )}
    >
      <CardHeader className="space-y-3 border-b border-border/60 bg-muted/30 pb-4">
        <div className="flex items-start justify-between gap-3">
          <div className="flex min-w-0 items-center gap-3">
            <div
              className={cn(
                'flex h-10 w-10 shrink-0 items-center justify-center rounded-xl',
                failed ? 'bg-red-100 text-red-700' : 'bg-accent text-accent-foreground',
              )}
            >
              <Icon className="h-5 w-5" />
            </div>
            <div className="min-w-0">
              <CardTitle className="truncate text-base">{result.agentName}</CardTitle>
              <p className="mt-0.5 text-xs text-muted-foreground">
                {formatDateTime(result.createdAt)}
              </p>
            </div>
          </div>
          <Badge
            variant="outline"
            className={cn(
              'shrink-0 border-transparent',
              failed ? 'bg-red-100 text-red-800' : 'bg-emerald-100 text-emerald-800',
            )}
          >
            {failed ? (
              <XCircle className="mr-1 h-3 w-3" />
            ) : (
              <CheckCircle2 className="mr-1 h-3 w-3" />
            )}
            {result.status}
          </Badge>
        </div>
      </CardHeader>
      <CardContent className="flex flex-1 flex-col gap-3 pt-4">
        {text ? (
          <>
            <div className="flex-1 whitespace-pre-wrap text-sm leading-relaxed text-foreground/90">
              {displayText}
            </div>
            <div className="flex flex-wrap items-center gap-2 border-t border-border/60 pt-3">
              <Button type="button" variant="outline" size="sm" onClick={() => void handleCopy()}>
                {copied ? <Check className="h-3.5 w-3.5" /> : <Copy className="h-3.5 w-3.5" />}
                {copied ? 'Copied' : 'Copy'}
              </Button>
              {long ? (
                <Button type="button" variant="ghost" size="sm" onClick={() => setExpanded((v) => !v)}>
                  {expanded ? (
                    <>
                      <ChevronUp className="h-3.5 w-3.5" />
                      Collapse
                    </>
                  ) : (
                    <>
                      <ChevronDown className="h-3.5 w-3.5" />
                      Expand
                    </>
                  )}
                </Button>
              ) : null}
            </div>
          </>
        ) : (
          <p className="text-sm text-muted-foreground">No response content.</p>
        )}
      </CardContent>
    </Card>
  )
}
