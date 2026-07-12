import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react'
import { authApi } from '../api/auth'

interface AuthContextValue {
  token: string | null
  email: string | null
  login: (token: string, email: string) => void
  logout: () => void
  isAuthenticated: boolean
  isLoading: boolean
}

const AuthContext = createContext<AuthContextValue | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(() => localStorage.getItem('token'))
  const [email, setEmail] = useState<string | null>(() => localStorage.getItem('email'))
  const [isLoading, setIsLoading] = useState(() => !!localStorage.getItem('token'))

  const logout = useCallback(() => {
    localStorage.removeItem('token')
    localStorage.removeItem('email')
    setToken(null)
    setEmail(null)
  }, [])

  const login = useCallback((newToken: string, newEmail: string) => {
    localStorage.setItem('token', newToken)
    localStorage.setItem('email', newEmail)
    setToken(newToken)
    setEmail(newEmail)
    setIsLoading(false)
  }, [])

  useEffect(() => {
    const savedToken = localStorage.getItem('token')
    if (!savedToken) {
      setIsLoading(false)
      return
    }

    authApi.me()
      .then((data) => {
        setEmail(data.email)
        setToken(savedToken)
      })
      .catch(() => logout())
      .finally(() => setIsLoading(false))
  }, [logout])

  const value = useMemo(
    () => ({ token, email, login, logout, isAuthenticated: !!token, isLoading }),
    [token, email, login, logout, isLoading],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}
