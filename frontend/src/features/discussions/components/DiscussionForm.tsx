import { useEffect, useState, type FormEvent } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import { toast } from 'sonner'
import { useCreateDiscussion } from '@/features/discussions/hooks/useDiscussions'
import { useTeams } from '@/features/teams/hooks/useTeams'
import { getErrorMessage, getFieldErrors } from '@/lib/api/client'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { Textarea } from '@/components/ui/textarea'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { cn } from '@/lib/utils'

export function DiscussionForm() {
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const teamsQuery = useTeams()
  const createDiscussion = useCreateDiscussion()

  const teams = teamsQuery.data ?? []
  const presetTeamId = searchParams.get('teamId') ?? ''

  const [teamId, setTeamId] = useState(presetTeamId)
  const [topic, setTopic] = useState('')
  const [question, setQuestion] = useState('')
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({})
  const [formError, setFormError] = useState<string | null>(null)

  useEffect(() => {
    if (presetTeamId) {
      setTeamId(presetTeamId)
      return
    }
    if (!teamId && teams[0]?.id) {
      setTeamId(teams[0].id)
    }
  }, [presetTeamId, teams, teamId])

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    setFieldErrors({})
    setFormError(null)

    const trimmedTopic = topic.trim()
    const trimmedQuestion = question.trim()
    const localErrors: Record<string, string> = {}

    if (!teamId) localErrors.teamId = 'Team is required'
    if (trimmedTopic.length < 3 || trimmedTopic.length > 200) {
      localErrors.topic = 'Topic must be between 3 and 200 characters'
    }
    if (trimmedQuestion.length < 5 || trimmedQuestion.length > 5000) {
      localErrors.question = 'Question must be between 5 and 5000 characters'
    }

    if (Object.keys(localErrors).length > 0) {
      setFieldErrors(localErrors)
      return
    }

    try {
      const discussion = await createDiscussion.mutateAsync({
        teamId,
        topic: trimmedTopic,
        question: trimmedQuestion,
        discussionMode: 'INDEPENDENT',
      })
      toast.success('Discussion created')
      navigate(`/discussions/${discussion.id}`)
    } catch (error) {
      const apiFields = getFieldErrors(error)
      if (Object.keys(apiFields).length > 0) setFieldErrors(apiFields)
      setFormError(getErrorMessage(error, 'Failed to create discussion'))
    }
  }

  return (
    <Card>
      <CardHeader>
        <CardTitle>New discussion</CardTitle>
        <CardDescription>
          Choose a team and define the question the council will answer.
        </CardDescription>
      </CardHeader>
      <CardContent>
        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="discussion-team">Team</Label>
            <select
              id="discussion-team"
              value={teamId}
              onChange={(e) => setTeamId(e.target.value)}
              disabled={teamsQuery.isLoading || createDiscussion.isPending}
              className={cn(
                'flex h-10 w-full rounded-md border border-input bg-card px-3 py-2 text-sm shadow-sm',
                'focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring',
                'disabled:cursor-not-allowed disabled:opacity-50',
              )}
            >
              {teams.length === 0 ? <option value="">No teams available</option> : null}
              {teams.map((team) => (
                <option key={team.id} value={team.id}>
                  {team.name}
                </option>
              ))}
            </select>
            {fieldErrors.teamId ? <p className="text-sm text-destructive">{fieldErrors.teamId}</p> : null}
          </div>

          <div className="space-y-2">
            <Label htmlFor="discussion-topic">Topic</Label>
            <Input
              id="discussion-topic"
              value={topic}
              onChange={(e) => setTopic(e.target.value)}
              placeholder="Koyala MVP Architecture"
              disabled={createDiscussion.isPending}
            />
            {fieldErrors.topic ? <p className="text-sm text-destructive">{fieldErrors.topic}</p> : null}
          </div>

          <div className="space-y-2">
            <Label htmlFor="discussion-question">Question</Label>
            <Textarea
              id="discussion-question"
              value={question}
              onChange={(e) => setQuestion(e.target.value)}
              placeholder="Design the MVP architecture for Koyala."
              className="min-h-[120px]"
              disabled={createDiscussion.isPending}
            />
            {fieldErrors.question ? (
              <p className="text-sm text-destructive">{fieldErrors.question}</p>
            ) : null}
          </div>

          {formError ? <p className="text-sm text-destructive">{formError}</p> : null}

          <div className="flex justify-end gap-2">
            <Button type="button" variant="outline" onClick={() => navigate('/discussions')}>
              Cancel
            </Button>
            <Button type="submit" disabled={createDiscussion.isPending || teams.length === 0}>
              {createDiscussion.isPending ? 'Starting…' : 'Start Discussion'}
            </Button>
          </div>
        </form>
      </CardContent>
    </Card>
  )
}
