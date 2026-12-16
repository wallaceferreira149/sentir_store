import { Link, Outlet, useNavigate } from '@tanstack/react-router'
import { LayoutDashboard, LogOut, Shirt, UserPlus, Users } from 'lucide-react'
import { useState } from 'react'
import { Button } from '@/components/ui/button'
import { auth } from '@/lib/auth'
import { sair } from '@/lib/api'
import { cn } from '@/lib/utils'

const navegacao = [
  { para: '/painel', rotulo: 'Painel', icone: LayoutDashboard },
  { para: '/clientes', rotulo: 'Clientes', icone: Users },
  { para: '/leads', rotulo: 'Leads', icone: UserPlus },
] as const

export function AppShell() {
  const navigate = useNavigate()
  const usuario = auth.usuario()
  const [saindo, setSaindo] = useState(false)

  async function encerrarSessao() {
    setSaindo(true)
    await sair()
    await navigate({ to: '/login' })
  }

  return (
    <div className="flex min-h-screen bg-background">
      <aside className="hidden w-64 flex-col border-r border-border bg-card md:flex">
        <div className="flex h-16 items-center gap-2 border-b border-border px-6">
          <Link to="/painel" className="flex items-center gap-2">
            <Shirt className="h-5 w-5 text-primary" />
            <span className="text-base font-semibold tracking-tight">Renata Store</span>
          </Link>
        </div>

        <nav className="flex-1 space-y-1 p-3">
          {navegacao.map((item) => (
            <Link
              key={item.para}
              to={item.para}
              activeOptions={{ exact: true }}
              className="flex items-center gap-3 rounded-md px-3 py-2 text-sm font-medium text-muted-foreground transition-colors hover:bg-muted hover:text-foreground"
              activeProps={{ className: 'bg-muted text-foreground' }}
            >
              <item.icone className="h-4 w-4" />
              {item.rotulo}
            </Link>
          ))}
        </nav>

        <div className="border-t border-border p-4">
          <p className="truncate text-sm font-medium">{usuario?.nome}</p>
          <p className="truncate text-xs text-muted-foreground">{usuario?.email}</p>
          <p className="mt-1 text-xs uppercase tracking-wide text-muted-foreground">
            {usuario?.papel === 'ADMIN' ? 'Administração' : usuario?.lojaNome}
          </p>
          <Link
            to="/"
            className="mt-3 inline-flex text-xs font-medium text-primary underline-offset-4 hover:underline"
          >
            Ver site público
          </Link>
        </div>
      </aside>

      <div className="flex min-w-0 flex-1 flex-col">
        <header className="flex h-16 items-center justify-between gap-4 border-b border-border bg-card px-4 md:px-6">
          <div className="flex items-center gap-2 md:hidden">
            <Shirt className="h-5 w-5 text-primary" />
            <span className="font-semibold">Renata Store</span>
          </div>

          <nav className="flex items-center gap-1 md:hidden">
            {navegacao.map((item) => (
              <Link
                key={item.para}
                to={item.para}
                activeOptions={{ exact: true }}
                className="rounded-md px-3 py-2 text-sm text-muted-foreground"
                activeProps={{ className: cn('bg-muted text-foreground') }}
              >
                {item.rotulo}
              </Link>
            ))}
          </nav>

          <div className="ml-auto flex items-center gap-3">
            <span className="hidden text-sm text-muted-foreground sm:inline">{usuario?.email}</span>
            <Button variant="outline" size="sm" onClick={encerrarSessao} disabled={saindo}>
              <LogOut className="h-4 w-4" />
              Sair
            </Button>
          </div>
        </header>

        <main className="flex-1 p-4 md:p-8">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
