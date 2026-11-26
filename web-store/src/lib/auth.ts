export type Papel = 'ADMIN' | 'LOJISTA'

export interface Usuario {
  id: string
  nome: string
  email: string
  papel: Papel
  lojaId?: string
  lojaNome?: string
}

export interface Sessao {
  accessToken: string
  refreshToken: string
  usuario: Usuario
}

const CHAVE = 'renata.sessao'

function ler(): Sessao | null {
  try {
    const bruto = localStorage.getItem(CHAVE)
    return bruto ? (JSON.parse(bruto) as Sessao) : null
  } catch {
    return null
  }
}

let sessao: Sessao | null = ler()

export const auth = {
  sessao: () => sessao,
  usuario: () => sessao?.usuario ?? null,
  autenticado: () => Boolean(sessao?.accessToken),
  salvar(nova: Sessao) {
    sessao = nova
    localStorage.setItem(CHAVE, JSON.stringify(nova))
  },
  atualizarTokens(accessToken: string, refreshToken: string) {
    if (!sessao) return
    sessao = { ...sessao, accessToken, refreshToken }
    localStorage.setItem(CHAVE, JSON.stringify(sessao))
  },
  limpar() {
    sessao = null
    localStorage.removeItem(CHAVE)
  },
}
