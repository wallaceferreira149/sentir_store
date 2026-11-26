import { useQuery } from '@tanstack/react-query'
import { Link } from '@tanstack/react-router'
import { ChevronLeft, ChevronRight, Plus, Search, Users } from 'lucide-react'
import { useDeferredValue, useState } from 'react'
import { Button } from '@/components/ui/button'
import { Card, CardContent } from '@/components/ui/card'
import { Input } from '@/components/ui/input'
import { formatarData, formatarTelefone } from '@/lib/format'
import { listarClientes } from './api'

const TAMANHO = 20

export function ClientesPage() {
  const [busca, setBusca] = useState('')
  const [pagina, setPagina] = useState(0)
  const buscaAdiada = useDeferredValue(busca)

  const { data, isLoading, isError } = useQuery({
    queryKey: ['clientes', buscaAdiada, pagina],
    queryFn: () => listarClientes(buscaAdiada, pagina),
  })

  const totalPaginas = data ? Math.max(1, Math.ceil(data.total / TAMANHO)) : 1

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight">Clientes</h1>
          <p className="text-sm text-muted-foreground">
            Cada cliente recebe um código pessoal para abrir o link do catálogo.
          </p>
        </div>
        <Link
          to="/clientes/novo"
          className="inline-flex h-10 items-center justify-center gap-2 rounded-md bg-primary px-4 text-sm font-medium text-primary-foreground transition-colors hover:bg-primary/90"
        >
          <Plus className="h-4 w-4" />
          Nova cliente
        </Link>
      </div>

      <Card>
        <CardContent className="space-y-4 p-4 md:p-6">
          <div className="relative max-w-sm">
            <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
            <Input
              className="pl-9"
              placeholder="Buscar por nome"
              value={busca}
              onChange={(evento) => {
                setBusca(evento.target.value)
                setPagina(0)
              }}
            />
          </div>

          {isLoading && <p className="text-sm text-muted-foreground">Carregando clientes…</p>}

          {isError && (
            <p className="rounded-md border border-destructive/30 bg-destructive/10 px-3 py-2 text-sm text-destructive">
              Não foi possível carregar as clientes.
            </p>
          )}

          {data && data.itens.length === 0 && (
            <div className="flex flex-col items-center gap-2 rounded-md border border-dashed border-border px-6 py-12 text-center">
              <Users className="h-8 w-8 text-muted-foreground" />
              <p className="font-medium">Nenhuma cliente encontrada</p>
              <p className="text-sm text-muted-foreground">
                Cadastre a primeira cliente para começar a enviar catálogos.
              </p>
              <Link
                to="/clientes/novo"
                className="mt-2 text-sm font-medium text-primary underline-offset-4 hover:underline"
              >
                Cadastrar cliente
              </Link>
            </div>
          )}

          {data && data.itens.length > 0 && (
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="border-b border-border text-left text-xs uppercase tracking-wide text-muted-foreground">
                    <th className="px-2 py-2 font-medium">Nome</th>
                    <th className="px-2 py-2 font-medium">Telefone</th>
                    <th className="px-2 py-2 font-medium">Cadastro</th>
                    <th className="px-2 py-2 font-medium">Status</th>
                  </tr>
                </thead>
                <tbody>
                  {data.itens.map((cliente) => (
                    <tr key={cliente.id} className="border-b border-border/60 last:border-0">
                      <td className="px-2 py-3 font-medium">{cliente.nome}</td>
                      <td className="px-2 py-3 text-muted-foreground">{formatarTelefone(cliente.telefone)}</td>
                      <td className="px-2 py-3 text-muted-foreground">{formatarData(cliente.criadoEm)}</td>
                      <td className="px-2 py-3">
                        <span className="rounded-full bg-secondary px-2 py-1 text-xs font-medium text-secondary-foreground">
                          {cliente.ativo ? 'Ativa' : 'Inativa'}
                        </span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          {data && data.total > TAMANHO && (
            <div className="flex items-center justify-between pt-2">
              <p className="text-sm text-muted-foreground">
                Página {pagina + 1} de {totalPaginas} · {data.total} cliente(s)
              </p>
              <div className="flex gap-2">
                <Button variant="outline" size="sm" disabled={pagina === 0} onClick={() => setPagina((p) => p - 1)}>
                  <ChevronLeft className="h-4 w-4" />
                  Anterior
                </Button>
                <Button
                  variant="outline"
                  size="sm"
                  disabled={pagina + 1 >= totalPaginas}
                  onClick={() => setPagina((p) => p + 1)}
                >
                  Próxima
                  <ChevronRight className="h-4 w-4" />
                </Button>
              </div>
            </div>
          )}
        </CardContent>
      </Card>
    </div>
  )
}
