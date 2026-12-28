import axios, { type AxiosError } from 'axios'

export interface ProblemDetail {
  type?: string
  title?: string
  status?: number
  detail?: string
  code?: string
  errors?: Record<string, string>
}

export class ApiError extends Error {
  readonly status: number
  readonly problem: ProblemDetail

  constructor(status: number, problem: ProblemDetail) {
    super(problem.detail ?? problem.title ?? 'Não foi possível concluir a operação')
    this.name = 'ApiError'
    this.status = status
    this.problem = problem
  }

  fieldError(field: string): string | undefined {
    return this.problem.errors?.[field]
  }
}

// Converte um AxiosError em ApiError (ignora cancelamento/abort)
export function toApiError(error: unknown): ApiError | null {
  if (!axios.isAxiosError(error)) return null
  if (error.code === 'ERR_CANCELED' || error.message?.includes('canceled')) return null

  const status = error.response?.status ?? 0
  const data = error.response?.data

  let problem: ProblemDetail = {
    status,
    detail: undefined,
    title: undefined,
    code: undefined,
    errors: undefined,
  }

  if (data && typeof data === 'object') {
    problem = {
      type: data.type,
      title: data.title,
      status: data.status,
      detail: data.detail,
      code: data.code,
      errors: data.errors,
    }
  } else {
    problem.detail = error.response?.statusText
  }

  return new ApiError(status, problem)
}
