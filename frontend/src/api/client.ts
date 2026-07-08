import type { ErrorResponse } from '../types/api'

export class ApiError extends Error {
  status: number
  errors?: Record<string, string>

  constructor(status: number, body: ErrorResponse) {
    super(body.message)
    this.status = status
    this.errors = body.errors
  }
}

function getToken(): string | null {
  return localStorage.getItem('token')
}

export async function apiFetch<T>(
  path: string,
  options: RequestInit = {},
  auth = true,
): Promise<T> {
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(options.headers as Record<string, string>),
  }

  if (auth) {
    const token = getToken()
    if (token) headers.Authorization = `Bearer ${token}`
  }

  const response = await fetch(path, { ...options, headers })

  if (response.status === 204) {
    return undefined as T
  }

  const text = await response.text()
  const data = text ? JSON.parse(text) : null

  if (!response.ok) {
    throw new ApiError(response.status, data ?? { message: 'Ошибка сервера' })
  }

  return data as T
}
