import { Navigate, Route, Routes } from 'react-router-dom'
import { AppShell } from '@/app/layout/AppShell'
import { AgentsPage } from '@/pages/AgentsPage'
import { DashboardPage } from '@/pages/DashboardPage'
import { DiscussionDetailPage } from '@/pages/DiscussionDetailPage'
import { DiscussionNewPage } from '@/pages/DiscussionNewPage'
import { DiscussionsPage } from '@/pages/DiscussionsPage'
import { TeamsPage } from '@/pages/TeamsPage'
import { TeamDetailPage } from '@/pages/TeamDetailPage'

export function AppRouter() {
  return (
    <Routes>
      <Route element={<AppShell />}>
        <Route index element={<Navigate to="/dashboard" replace />} />
        <Route path="dashboard" element={<DashboardPage />} />
        <Route path="teams" element={<TeamsPage />} />
        <Route path="teams/:id" element={<TeamDetailPage />} />
        <Route path="agents" element={<AgentsPage />} />
        <Route path="discussions" element={<DiscussionsPage />} />
        <Route path="discussions/new" element={<DiscussionNewPage />} />
        <Route path="discussions/:id" element={<DiscussionDetailPage />} />
        <Route path="*" element={<Navigate to="/dashboard" replace />} />
      </Route>
    </Routes>
  )
}
