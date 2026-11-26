import { useQuery } from '@tanstack/react-query'
import { Link } from '@tanstack/react-router'
import { ArrowRight, BookOpen, Users } from 'lucide-react'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { api } from '@/lib/api'
import { auth } from '@/lib/auth'
import { listarClientes, type Pagina } from '@/features/clientes/api'

interface ResumoCatalogo {
  id: string
  nome: string
  status: string
}

export function DashboardPage() {
  const usuario = auth.usuario()

  const clientes = useQuery({
    queryKey: ['clientes-total'],
    queryFn: () => listarClientes('', 0),
  })

  const catalogos = useQuery({
    queryKey: ['catalogos-total'],
    queryFn: () => api.get<Pagina<ResumoCatalogo>>('/api/v1/catalogos?tamanho=1'),
  })

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight">Painel</h1>
        <p className="text-sm text-muted-foreground">
          Olá, {usuario?.nome?.split(' ')[0] ?? 'seja bem-vinda'}. Este é o resumo da operação.
        </p>
      </div>

      <div className="grid gap-4 sm:grid-cols-2">
        <Card>
          <CardHeader className="flex-row items-center justify-between space-y-0">
            <div>
              <CardDescription>Clientes cadastradas</CardDescription>
              <CardTitle className="mt-1 text-3xl">
                {clientes.isLoading ? '…' : (clientes.data?.total ?? 0)}
              </CardTitle>
            </div>
            <Users className="h-8 w-8 text-primary/70" />
          </CardHeader>
          <CardContent>
            <Link to="/clientes" className="inline-flex items-center gap-1 text-sm font-medium text-primary">
              Gerenciar clientes
              <ArrowRight className="h-4 w-4" />
            </Link>
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="flex-row items-center justify-between space-y-0">
            <div>
              <CardDescription>Catálogos</CardDescription>
              <CardTitle className="mt-1 text-3xl">
                {catalogos.isLoading ? '…' : (catalogos.data?.total ?? 0)}
              </CardTitle>
            </div>
            <BookOpen className="h-8 w-8 text-primary/70" />
          </CardHeader>
          <CardContent>
            <p className="text-sm text-muted-foreground">
              A gestão de catálogos e seleções chega na próxima etapa da fundação.
            </p>
          </CardContent>
        </Card>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Primeiros passos</CardTitle>
          <CardDescription>O caminho para a primeira venda sem planilha.</CardDescription>
        </CardHeader>
        <CardContent className="space-y-3 text-sm">
          <div className="flex items-start gap-3">
            <span className="mt-0.5 flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-secondary text-xs font-semibold">
              1
            </span>
            <p>
              Cadastre a cliente e envie o código de acesso pelo WhatsApp.{' '}
              <Link to="/clientes/novo" className="font-medium text-primary underline-offset-4 hover:underline">
                Cadastrar agora
              </Link>
            </p>
          </div>
          <div className="flex items-start gap-3">
            <span className="mt-0.5 flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-secondary text-xs font-semibold">
              2
            </span>
            <p>Cadastre o catálogo da fábrica com o PDF e o link público.</p>
          </div>
          <div className="flex items-start gap-3">
            <span className="mt-0.5 flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-secondary text-xs font-semibold">
              3
            </span>
            <p>Confirme as peças, feche o pedido e acompanhe o financeiro.</p>
          </div>
        </CardContent>
      </Card>
    </div>
  )
}
