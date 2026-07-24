import { useMemo, useState } from 'react'
import { Outlet, useLocation } from 'react-router-dom'
import { Header } from '@/app/layout/Header'
import { Sidebar } from '@/app/layout/Sidebar'

const titles: Record<string, string> = {
  '/dashboard': 'Dashboard',
  '/teams': 'Teams',
  '/agents': 'Agents',
  '/discussions': 'Discussions',
  '/discussions/new': 'New Discussion',
}

export function AppShell() {
  const location = useLocation()
  const [mobileOpen, setMobileOpen] = useState(false)
  const [collapsed, setCollapsed] = useState(false)

  const title = useMemo(() => {
    if (location.pathname.startsWith('/teams/')) return 'Team Details'
    if (
      location.pathname.startsWith('/discussions/') &&
      location.pathname !== '/discussions/new'
    ) {
      return 'Discussion'
    }
    return titles[location.pathname] ?? 'Koyala'
  }, [location.pathname])

  return (
    <div className="flex min-h-screen">
      <Sidebar
        mobileOpen={mobileOpen}
        onCloseMobile={() => setMobileOpen(false)}
        collapsed={collapsed}
        onToggleCollapsed={() => setCollapsed((value) => !value)}
      />
      <div className="flex min-w-0 flex-1 flex-col">
        <Header title={title} onOpenMobileNav={() => setMobileOpen(true)} />
        <main className="flex-1 px-4 py-6 md:px-8 md:py-8 lg:px-10">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
