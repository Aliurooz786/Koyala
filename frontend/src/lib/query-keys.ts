export const queryKeys = {
  teams: ['teams'] as const,
  team: (id: string) => ['team', id] as const,
  agents: (teamId: string) => ['agents', { teamId }] as const,
  agent: (id: string) => ['agent', id] as const,
}
