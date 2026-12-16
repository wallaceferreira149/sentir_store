import { auth, type Sessao } from './auth'

// Em dev o Vite faz proxy de /api para o backend; em produção o mesmo domínio serve os dois.
const BASE = import.meta.env.VITE_API_URL ?? ''

export interface ProblemDetail {
  type?: string
  title?: string
  status?: number
  detail?: string
  codigo?: string
  errors?: Record<string, string>
}

export class ApiError extends Error {
  readonly status: number
  readonly problem: ProblemDetail

  constructor(status: number, problem: ProblemDetail) {
    super(problem.detail ?? problem.title ?? 'Não foi possível concluir a operação.')
    this.name = 'ApiError'
    this.status = status
    this.problem = problem
  }

  erroDeCampo(campo: string): string | undefined {
    return this.problem.errors?.[campo]
  }
}

let renovacaoEmCurso: Promise<boolean> | null = null

async function renovarSessao(): Promise<boolean> {
  const atual = auth.sessao()
  if (!atual?.refreshToken) return false

  renovacaoEmCurso ??= (async () => {
    try {
      const resposta = await fetch(`${BASE}/api/v1/auth/refresh`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ refreshToken: atual.refreshToken }),
      })
      if (!resposta.ok) return false
      const dados = (await resposta.json()) as { accessToken: string; refreshToken: string }
      auth.atualizarTokens(dados.accessToken, dados.refreshToken)
      return true
    } catch {
      return false
    } finally {
      renovacaoEmCurso = null
    }
  })()

  return renovacaoEmCurso
}

async function requisitar<T>(caminho: string, init: RequestInit, tentarRenovar: boolean): Promise<T> {
  const sessao = auth.sessao()
  const cabecalhos = new Headers(init.headers)
  if (!(init.body instanceof FormData)) {
    cabecalhos.set('Content-Type', 'application/json')
  }
  if (sessao?.accessToken) {
    cabecalhos.set('Authorization', `Bearer ${sessao.accessToken}`)
  }

  const resposta = await fetch(`${BASE}${caminho}`, { ...init, headers: cabecalhos })

  if (resposta.status === 401 && tentarRenovar && sessao) {
    const renovou = await renovarSessao()
    if (renovou) return requisitar<T>(caminho, init, false)
    auth.limpar()
    window.location.assign('/login')
    throw new ApiError(401, { detail: 'Sessão expirada.' })
  }

  if (!resposta.ok) {
    let problema: ProblemDetail = { status: resposta.status }
    try {
      problema = (await resposta.json()) as ProblemDetail
    } catch {
      problema.detail = resposta.statusText
    }
    throw new ApiError(resposta.status, problema)
  }

  if (resposta.status === 204) return undefined as T
  const texto = await resposta.text()
  return (texto ? JSON.parse(texto) : undefined) as T
}

export const api = {
  get: <T>(caminho: string) => requisitar<T>(caminho, { method: 'GET' }, true),
  post: <T>(caminho: string, corpo?: unknown) =>
    requisitar<T>(caminho, { method: 'POST', body: corpo === undefined ? undefined : JSON.stringify(corpo) }, true),
  put: <T>(caminho: string, corpo?: unknown) =>
    requisitar<T>(caminho, { method: 'PUT', body: corpo === undefined ? undefined : JSON.stringify(corpo) }, true),
  patch: <T>(caminho: string, corpo?: unknown) =>
    requisitar<T>(caminho, { method: 'PATCH', body: corpo === undefined ? undefined : JSON.stringify(corpo) }, true),
  delete: <T>(caminho: string) => requisitar<T>(caminho, { method: 'DELETE' }, true),
  upload: <T>(caminho: string, arquivo: File, campos: Record<string, string> = {}) => {
    const dados = new FormData()
    dados.append('arquivo', arquivo)
    for (const [chave, valor] of Object.entries(campos)) dados.append(chave, valor)
    return requisitar<T>(caminho, { method: 'POST', body: dados }, true)
  },
}

export async function login(email: string, senha: string): Promise<Sessao> {
  const resposta = await fetch(`${BASE}/api/v1/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, senha }),
  })
  if (!resposta.ok) {
    let problema: ProblemDetail = { status: resposta.status }
    try {
      problema = (await resposta.json()) as ProblemDetail
    } catch {
      problema.detail = resposta.statusText
    }
    throw new ApiError(resposta.status, problema)
  }
  const dados = (await resposta.json()) as Sessao & { expiresIn: number; tokenType: string }
  const sessao: Sessao = {
    accessToken: dados.accessToken,
    refreshToken: dados.refreshToken,
    usuario: dados.usuario,
  }
  auth.salvar(sessao)
  return sessao
}

export async function sair(): Promise<void> {
  const sessao = auth.sessao()
  if (sessao?.refreshToken) {
    try {
      await fetch(`${BASE}/api/v1/auth/logout`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ refreshToken: sessao.refreshToken }),
      })
    } catch {
      // Ignora falha de rede: a sessão local é limpa de qualquer forma.
    }
  }
  auth.limpar()
}
