import { createRootRoute, createRoute, createRouter, Outlet, redirect } from '@tanstack/react-router'
import { AppShell } from '@/components/app-shell'
import { LoginPage } from '@/features/auth/login-page'
import { ClientesPage } from '@/features/clientes/clientes-page'
import { NovoClientePage } from '@/features/clientes/novo-cliente-page'
import { DashboardPage } from '@/features/dashboard/dashboard-page'
import { LandingPage } from '@/features/landing/landing-page'
import { PrivacidadePage } from '@/features/landing/privacidade-page'
import { LeadsPage } from '@/features/leads/leads-page'
import { auth } from '@/lib/auth'

const raiz = createRootRoute({
  component: () => <Outlet />,
})

const rotaLanding = createRoute({
  getParentRoute: () => raiz,
  path: '/',
  component: LandingPage,
})

const rotaPrivacidade = createRoute({
  getParentRoute: () => raiz,
  path: '/privacidade',
  component: PrivacidadePage,
})

const rotaLogin = createRoute({
  getParentRoute: () => raiz,
  path: '/login',
  beforeLoad: () => {
    if (auth.autenticado()) {
      throw redirect({ to: '/painel' })
    }
  },
  component: LoginPage,
})

const rotaAutenticada = createRoute({
  getParentRoute: () => raiz,
  id: 'autenticada',
  beforeLoad: () => {
    if (!auth.autenticado()) {
      throw redirect({ to: '/login' })
    }
  },
  component: AppShell,
})

const rotaPainel = createRoute({
  getParentRoute: () => rotaAutenticada,
  path: '/painel',
  component: DashboardPage,
})

const rotaClientes = createRoute({
  getParentRoute: () => rotaAutenticada,
  path: '/clientes',
  component: ClientesPage,
})

const rotaNovoCliente = createRoute({
  getParentRoute: () => rotaAutenticada,
  path: '/clientes/novo',
  component: NovoClientePage,
})

const rotaLeads = createRoute({
  getParentRoute: () => rotaAutenticada,
  path: '/leads',
  component: LeadsPage,
})

const arvore = raiz.addChildren([
  rotaLanding,
  rotaPrivacidade,
  rotaLogin,
  rotaAutenticada.addChildren([rotaPainel, rotaClientes, rotaNovoCliente, rotaLeads]),
])

export const router = createRouter({
  routeTree: arvore,
  defaultPreload: 'intent',
})

declare module '@tanstack/react-router' {
  interface Register {
    router: typeof router
  }
}
