import { Loader2, Play } from 'lucide-react'
import { Button } from '@/components/ui/button'

interface RunDiscussionButtonProps {
  disabled?: boolean
  loading?: boolean
  onClick: () => void
}

export function RunDiscussionButton({ disabled, loading, onClick }: RunDiscussionButtonProps) {
  return (
    <Button onClick={onClick} disabled={disabled || loading}>
      {loading ? <Loader2 className="h-4 w-4 animate-spin" /> : <Play className="h-4 w-4" />}
      {loading ? 'Starting…' : 'Run Discussion'}
    </Button>
  )
}
