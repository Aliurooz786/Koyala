import { Link } from 'react-router-dom'
import { ArrowLeft } from 'lucide-react'
import { DiscussionForm } from '@/features/discussions/components/DiscussionForm'
import { PageHeader } from '@/components/shared/PageStates'
import { Button } from '@/components/ui/button'

export function DiscussionNewPage() {
  return (
    <div>
      <Button asChild variant="ghost" className="mb-4 -ml-2">
        <Link to="/discussions">
          <ArrowLeft className="h-4 w-4" />
          Back to Discussions
        </Link>
      </Button>
      <PageHeader
        title="Create Discussion"
        description="Pick a team, set a topic, and ask the council a question."
      />
      <div className="max-w-2xl">
        <DiscussionForm />
      </div>
    </div>
  )
}
