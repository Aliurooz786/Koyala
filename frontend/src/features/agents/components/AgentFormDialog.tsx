import { useEffect, useState, type FormEvent } from 'react'
import { toast } from 'sonner'
import { useCreateAgent, useUpdateAgent } from '@/features/agents/hooks/useAgents'
import { getErrorMessage, getFieldErrors } from '@/lib/api/client'
import type { Agent, AgentStatus } from '@/types/agent'
import { Button } from '@/components/ui/button'
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Textarea } from '@/components/ui/textarea'
import { cn } from '@/lib/utils'

interface AgentFormDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  teamId: string
  agent?: Agent | null
}

const DEFAULT_PROMPT =
  'You are a senior software architect focused on scalable MVP design, clear trade-offs, and practical recommendations.'

export function AgentFormDialog({ open, onOpenChange, teamId, agent }: AgentFormDialogProps) {
  const isEdit = Boolean(agent)
  const createAgent = useCreateAgent()
  const updateAgent = useUpdateAgent(teamId)

  const [name, setName] = useState('')
  const [description, setDescription] = useState('')
  const [systemPrompt, setSystemPrompt] = useState(DEFAULT_PROMPT)
  const [status, setStatus] = useState<AgentStatus>('ACTIVE')
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({})
  const [formError, setFormError] = useState<string | null>(null)

  const pending = createAgent.isPending || updateAgent.isPending

  useEffect(() => {
    if (!open) return
    if (agent) {
      setName(agent.name)
      setDescription(agent.description ?? '')
      setSystemPrompt(agent.systemPrompt)
      setStatus(agent.status)
    } else {
      setName('')
      setDescription('')
      setSystemPrompt(DEFAULT_PROMPT)
      setStatus('ACTIVE')
    }
    setFieldErrors({})
    setFormError(null)
  }, [open, agent])

  function handleOpenChange(next: boolean) {
    onOpenChange(next)
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    setFieldErrors({})
    setFormError(null)

    const trimmedName = name.trim()
    const trimmedDescription = description.trim()
    const trimmedPrompt = systemPrompt.trim()
    const localErrors: Record<string, string> = {}

    if (trimmedName.length < 3 || trimmedName.length > 100) {
      localErrors.name = 'Name must be between 3 and 100 characters'
    }
    if (trimmedDescription.length > 500) {
      localErrors.description = 'Description must not exceed 500 characters'
    }
    if (trimmedPrompt.length < 20 || trimmedPrompt.length > 10000) {
      localErrors.systemPrompt = 'System prompt must be between 20 and 10000 characters'
    }

    if (Object.keys(localErrors).length > 0) {
      setFieldErrors(localErrors)
      return
    }

    try {
      if (isEdit && agent) {
        await updateAgent.mutateAsync({
          id: agent.id,
          payload: {
            name: trimmedName,
            description: trimmedDescription || undefined,
            systemPrompt: trimmedPrompt,
            status,
          },
        })
        toast.success(`Agent “${trimmedName}” updated`)
      } else {
        await createAgent.mutateAsync({
          teamId,
          name: trimmedName,
          description: trimmedDescription || undefined,
          systemPrompt: trimmedPrompt,
          status,
        })
        toast.success(`Agent “${trimmedName}” created`)
      }
      handleOpenChange(false)
    } catch (error) {
      const apiFields = getFieldErrors(error)
      if (Object.keys(apiFields).length > 0) {
        setFieldErrors(apiFields)
      }
      setFormError(getErrorMessage(error, isEdit ? 'Failed to update agent' : 'Failed to create agent'))
    }
  }

  return (
    <Dialog open={open} onOpenChange={handleOpenChange}>
      <DialogContent className="max-h-[90vh] overflow-y-auto sm:max-w-xl">
        <DialogHeader>
          <DialogTitle>{isEdit ? 'Edit Agent' : 'Create Agent'}</DialogTitle>
          <DialogDescription>
            {isEdit
              ? 'Update this agent’s role, prompt, and status.'
              : 'Add a council member to this team. Name must be at least 3 characters.'}
          </DialogDescription>
        </DialogHeader>
        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="agent-name">Name</Label>
            <Input
              id="agent-name"
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="Architect"
              disabled={pending}
              autoFocus
            />
            {fieldErrors.name ? <p className="text-sm text-destructive">{fieldErrors.name}</p> : null}
          </div>

          <div className="space-y-2">
            <Label htmlFor="agent-description">Description</Label>
            <Textarea
              id="agent-description"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Owns system design and trade-off analysis"
              disabled={pending}
            />
            {fieldErrors.description ? (
              <p className="text-sm text-destructive">{fieldErrors.description}</p>
            ) : null}
          </div>

          <div className="space-y-2">
            <Label htmlFor="agent-prompt">System prompt</Label>
            <Textarea
              id="agent-prompt"
              value={systemPrompt}
              onChange={(e) => setSystemPrompt(e.target.value)}
              className="min-h-[140px] font-mono text-xs"
              disabled={pending}
            />
            {fieldErrors.systemPrompt ? (
              <p className="text-sm text-destructive">{fieldErrors.systemPrompt}</p>
            ) : null}
          </div>

          <div className="space-y-2">
            <Label htmlFor="agent-status">Status</Label>
            <select
              id="agent-status"
              value={status}
              onChange={(e) => setStatus(e.target.value as AgentStatus)}
              disabled={pending}
              className={cn(
                'flex h-10 w-full rounded-md border border-input bg-card px-3 py-2 text-sm shadow-sm',
                'focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring',
                'disabled:cursor-not-allowed disabled:opacity-50',
              )}
            >
              <option value="ACTIVE">ACTIVE</option>
              <option value="INACTIVE">INACTIVE</option>
            </select>
            {fieldErrors.status ? <p className="text-sm text-destructive">{fieldErrors.status}</p> : null}
          </div>

          {formError ? <p className="text-sm text-destructive">{formError}</p> : null}

          <DialogFooter>
            <Button type="button" variant="outline" onClick={() => handleOpenChange(false)}>
              Cancel
            </Button>
            <Button type="submit" disabled={pending}>
              {pending ? 'Saving…' : isEdit ? 'Save changes' : 'Create Agent'}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  )
}
