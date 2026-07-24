import { toast } from 'sonner'
import { useDeleteAgent } from '@/features/agents/hooks/useAgents'
import { getErrorMessage } from '@/lib/api/client'
import type { Agent } from '@/types/agent'
import { Button } from '@/components/ui/button'
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog'

interface DeleteAgentDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  teamId: string
  agent: Agent | null
}

export function DeleteAgentDialog({ open, onOpenChange, teamId, agent }: DeleteAgentDialogProps) {
  const deleteAgent = useDeleteAgent(teamId)

  async function handleDelete() {
    if (!agent) return
    try {
      await deleteAgent.mutateAsync(agent.id)
      toast.success(`Agent “${agent.name}” deleted`)
      onOpenChange(false)
    } catch (error) {
      toast.error(getErrorMessage(error, 'Failed to delete agent'))
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>Delete agent</DialogTitle>
          <DialogDescription>
            {agent
              ? `Remove “${agent.name}” from this team? This cannot be undone.`
              : 'Remove this agent from the team?'}
          </DialogDescription>
        </DialogHeader>
        <DialogFooter>
          <Button type="button" variant="outline" onClick={() => onOpenChange(false)}>
            Cancel
          </Button>
          <Button
            type="button"
            variant="destructive"
            disabled={deleteAgent.isPending || !agent}
            onClick={() => void handleDelete()}
          >
            {deleteAgent.isPending ? 'Deleting…' : 'Delete'}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
