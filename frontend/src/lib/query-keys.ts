export const queryKeys = {
  teams: ['teams'] as const,
  team: (id: string) => ['team', id] as const,
  agents: (teamId: string) => ['agents', { teamId }] as const,
  agent: (id: string) => ['agent', id] as const,
  discussions: (teamId?: string) => ['discussions', 'history', { teamId }] as const,
  discussion: (id: string) => ['discussion', id] as const,
}
