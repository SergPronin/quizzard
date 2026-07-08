import { apiFetch } from './client'
import type { AuthResponse } from '../types/api'

export const authApi = {
  register: (email: string, password: string) =>
    apiFetch<AuthResponse>('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    }, false),

  login: (email: string, password: string) =>
    apiFetch<AuthResponse>('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    }, false),

  me: () => apiFetch<{ email: string }>('/api/users/me'),
}
