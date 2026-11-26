import { createRootRoute, createRoute, createRouter, Outlet, redirect } from '@tanstack/react-router'
import { AppShell } from '@/components/app-shell'
import { LoginPage } from '@/features/auth/login-page'
import { ClientesPage } from '@/features/clientes/clientes-page'
import { NovoClientePage } from '@/features/clientes/novo-cliente-page'
import { DashboardPage } from '@/features/dashboard/dashboard-page'
import { auth } from '@/lib/auth'

const raiz = createRootRoute({
  component: () => <Outlet />,
})

const rotaLogin = createRoute({
  getParentRoute: () => raiz,
  path: '/login',
  beforeLoad: () => {
    if (auth.autenticado()) {
      throw redirect({ to: '/' })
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
  path: '/',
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

const arvore = raiz.addChildren([
  rotaLogin,
  rotaAutenticada.addChildren([rotaPainel, rotaClientes, rotaNovoCliente]),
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
