import { Menu } from 'lucide-react'
import { Button } from '@/components/ui/button'

interface HeaderProps {
  title: string
  onOpenMobileNav: () => void
}

export function Header({ title, onOpenMobileNav }: HeaderProps) {
  return (
    <header className="sticky top-0 z-30 flex h-16 items-center gap-3 border-b border-border/80 bg-background/85 px-4 backdrop-blur-md md:px-8">
      <Button variant="ghost" size="icon" className="lg:hidden" onClick={onOpenMobileNav}>
        <Menu className="h-5 w-5" />
        <span className="sr-only">Open navigation</span>
      </Button>
      <div className="min-w-0 flex-1">
        <p className="truncate font-display text-sm font-semibold text-foreground md:text-base">
          {title}
        </p>
        <p className="hidden text-xs text-muted-foreground sm:block">
          Koyala · AI Team Discussion Platform
        </p>
      </div>
      <div className="hidden items-center gap-2 sm:flex">
        <span className="rounded-md border border-border bg-card px-2.5 py-1 font-display text-xs font-semibold tracking-wide text-primary">
          Koyala
        </span>
      </div>
    </header>
  )
}
