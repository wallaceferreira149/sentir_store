import { api } from '@/lib/api'

export interface Pagina<T> {
  itens: T[]
  pagina: number
  tamanho: number
  total: number
}

export interface LeadResumo {
  id: string
  nome: string
  telefone: string
  cidade?: string
  consentimentoEm: string
  origem: string
  criadoEm: string
}

export interface NovoLead {
  nome: string
  telefone: string
  cidade?: string
  consentimento: boolean
  website?: string
}

export function criarLead(dados: NovoLead) {
  return api.post<LeadResumo>('/api/v1/leads', dados)
}

export function listarLeads(busca: string, pagina: number) {
  const parametros = new URLSearchParams({ pagina: String(pagina), tamanho: '20' })
  if (busca.trim()) parametros.set('busca', busca.trim())
  return api.get<Pagina<LeadResumo>>(`/api/v1/leads?${parametros.toString()}`)
}
