import { useQuery } from '@tanstack/react-query'
import { ChevronLeft, ChevronRight, MessageCircle, Search, UserPlus } from 'lucide-react'
import { useDeferredValue, useState } from 'react'
import { Button } from '@/components/ui/button'
import { Card, CardContent } from '@/components/ui/card'
import { Input } from '@/components/ui/input'
import { formatarData, formatarTelefone } from '@/lib/format'
import { listarLeads } from './api'

const TAMANHO = 20

export function LeadsPage() {
  const [busca, setBusca] = useState('')
  const [pagina, setPagina] = useState(0)
  const buscaAdiada = useDeferredValue(busca)

  const { data, isLoading, isError } = useQuery({
    queryKey: ['leads', buscaAdiada, pagina],
    queryFn: () => listarLeads(buscaAdiada, pagina),
  })

  const totalPaginas = data ? Math.max(1, Math.ceil(data.total / TAMANHO)) : 1

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight">Leads da landing</h1>
        <p className="text-sm text-muted-foreground">
          Contatos que pediram para receber os catálogos. Fale pelo WhatsApp para iniciar o atendimento.
        </p>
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

          {isLoading && <p className="text-sm text-muted-foreground">Carregando leads…</p>}

          {isError && (
            <p className="rounded-md border border-destructive/30 bg-destructive/10 px-3 py-2 text-sm text-destructive">
              Não foi possível carregar os leads.
            </p>
          )}

          {data && data.itens.length === 0 && (
            <div className="flex flex-col items-center gap-2 rounded-md border border-dashed border-border px-6 py-12 text-center">
              <UserPlus className="h-8 w-8 text-muted-foreground" />
              <p className="font-medium">Nenhum lead por aqui ainda</p>
              <p className="text-sm text-muted-foreground">
                Compartilhe a landing para começar a receber contatos interessados.
              </p>
            </div>
          )}

          {data && data.itens.length > 0 && (
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="border-b border-border text-left text-xs uppercase tracking-wide text-muted-foreground">
                    <th className="px-2 py-2 font-medium">Nome</th>
                    <th className="px-2 py-2 font-medium">WhatsApp</th>
                    <th className="px-2 py-2 font-medium">Cidade</th>
                    <th className="px-2 py-2 font-medium">Recebido em</th>
                    <th className="px-2 py-2 font-medium text-right">Ação</th>
                  </tr>
                </thead>
                <tbody>
                  {data.itens.map((lead) => {
                    const digitos = lead.telefone.replace(/\D/g, '')
                    const numero = digitos.startsWith('55') && digitos.length > 11 ? digitos : `55${digitos}`
                    const mensagem = `Oi, ${lead.nome.split(' ')[0]}! Aqui é da Renata Store. Vi que você quer receber nossos catálogos. Posso te contar como funciona?`
                    return (
                      <tr key={lead.id} className="border-b border-border/60 last:border-0">
                        <td className="px-2 py-3 font-medium">{lead.nome}</td>
                        <td className="px-2 py-3 text-muted-foreground">{formatarTelefone(lead.telefone)}</td>
                        <td className="px-2 py-3 text-muted-foreground">{lead.cidade ?? '—'}</td>
                        <td className="px-2 py-3 text-muted-foreground">{formatarData(lead.criadoEm)}</td>
                        <td className="px-2 py-3 text-right">
                          <a
                            href={`https://wa.me/${numero}?text=${encodeURIComponent(mensagem)}`}
                            target="_blank"
                            rel="noreferrer"
                            className="inline-flex h-9 items-center gap-1.5 rounded-md border border-input bg-card px-3 text-xs font-medium transition-colors hover:bg-muted"
                          >
                            <MessageCircle className="h-3.5 w-3.5" />
                            Chamar
                          </a>
                        </td>
                      </tr>
                    )
                  })}
                </tbody>
              </table>
            </div>
          )}

          {data && data.total > TAMANHO && (
            <div className="flex items-center justify-between pt-2">
              <p className="text-sm text-muted-foreground">
                Página {pagina + 1} de {totalPaginas} · {data.total} lead(s)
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
