import type { ApiProblem, IncomeSummary, Shift, ShiftInput, WorkerProfile } from './types'

export class ApiError extends Error {
  readonly status: number
  readonly code?: string

  constructor(
    message: string,
    status: number,
    code?: string,
  ) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.code = code
  }
}

let tokenProvider: (() => Promise<string | undefined>) | undefined

export function setTokenProvider(provider: () => Promise<string | undefined>) {
  tokenProvider = provider
}

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const token = await tokenProvider?.()
  const response = await fetch(path, {
    ...init,
    headers: {
      ...(init.body ? { 'Content-Type': 'application/json' } : {}),
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...init.headers,
    },
  })

  if (!response.ok) {
    let problem: ApiProblem = {}
    try {
      problem = await response.json() as ApiProblem
    } catch {
      // Use the status text when an upstream error does not return a problem body.
    }
    throw new ApiError(problem.detail || response.statusText || 'Request failed', response.status, problem.code)
  }

  if (response.status === 204) return undefined as T
  return response.json() as Promise<T>
}

export const api = {
  getProfile: () => request<WorkerProfile>('/api/v1/me/profile'),
  saveProfile: (profile: WorkerProfile) => request<WorkerProfile>('/api/v1/me/profile', {
    method: 'PUT', body: JSON.stringify(profile),
  }),
  listShifts: (from: string, to: string) => request<Shift[]>(`/api/v1/shifts?from=${from}&to=${to}`),
  createShift: (shift: ShiftInput) => request<Shift>('/api/v1/shifts', {
    method: 'POST', body: JSON.stringify(shift),
  }),
  updateShift: (id: string, shift: ShiftInput) => request<Shift>(`/api/v1/shifts/${id}`, {
    method: 'PUT', body: JSON.stringify(shift),
  }),
  deleteShift: (id: string) => request<void>(`/api/v1/shifts/${id}`, { method: 'DELETE' }),
  getSummary: (from: string, to: string, groupBy: IncomeSummary['grouping']) =>
    request<IncomeSummary>(`/api/v1/income/summary?from=${from}&to=${to}&groupBy=${groupBy}`),
}
