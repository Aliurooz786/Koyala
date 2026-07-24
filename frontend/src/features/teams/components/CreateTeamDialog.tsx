import { useState, type FormEvent } from 'react'
import { toast } from 'sonner'
import { useCreateTeam } from '@/features/teams/hooks/useTeams'
import { getErrorMessage, getFieldErrors } from '@/lib/api/client'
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

interface CreateTeamDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
}

export function CreateTeamDialog({ open, onOpenChange }: CreateTeamDialogProps) {
  const createTeam = useCreateTeam()
  const [name, setName] = useState('')
  const [description, setDescription] = useState('')
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({})
  const [formError, setFormError] = useState<string | null>(null)

  function resetForm() {
    setName('')
    setDescription('')
    setFieldErrors({})
    setFormError(null)
  }

  function handleOpenChange(next: boolean) {
    if (!next) resetForm()
    onOpenChange(next)
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    setFieldErrors({})
    setFormError(null)

    const trimmedName = name.trim()
    const trimmedDescription = description.trim()
    const localErrors: Record<string, string> = {}

    if (trimmedName.length < 3 || trimmedName.length > 100) {
      localErrors.name = 'Name must be between 3 and 100 characters'
    }
    if (trimmedDescription.length > 500) {
      localErrors.description = 'Description must not exceed 500 characters'
    }

    if (Object.keys(localErrors).length > 0) {
      setFieldErrors(localErrors)
      return
    }

    try {
      const team = await createTeam.mutateAsync({
        name: trimmedName,
        description: trimmedDescription || undefined,
      })
      toast.success(`Team “${team.name}” created`)
      handleOpenChange(false)
    } catch (error) {
      const apiFields = getFieldErrors(error)
      if (Object.keys(apiFields).length > 0) {
        setFieldErrors(apiFields)
      }
      setFormError(getErrorMessage(error, 'Failed to create team'))
    }
  }

  return (
    <Dialog open={open} onOpenChange={handleOpenChange}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>Create Team</DialogTitle>
          <DialogDescription>
            Teams are councils of AI agents. Create one to staff later in Sprint 2.
          </DialogDescription>
        </DialogHeader>
        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="team-name">Name</Label>
            <Input
              id="team-name"
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="Engineering Council"
              autoFocus
              disabled={createTeam.isPending}
            />
            {fieldErrors.name ? <p className="text-sm text-destructive">{fieldErrors.name}</p> : null}
          </div>
          <div className="space-y-2">
            <Label htmlFor="team-description">Description</Label>
            <Textarea
              id="team-description"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Cross-functional AI council for architecture reviews"
              disabled={createTeam.isPending}
            />
            {fieldErrors.description ? (
              <p className="text-sm text-destructive">{fieldErrors.description}</p>
            ) : null}
          </div>
          {formError ? <p className="text-sm text-destructive">{formError}</p> : null}
          <DialogFooter>
            <Button type="button" variant="outline" onClick={() => handleOpenChange(false)}>
              Cancel
            </Button>
            <Button type="submit" disabled={createTeam.isPending}>
              {createTeam.isPending ? 'Creating…' : 'Create Team'}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  )
}
