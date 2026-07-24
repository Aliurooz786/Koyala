export const queryKeys = {
  teams: ['teams'] as const,
  team: (id: string) => ['team', id] as const,
}
