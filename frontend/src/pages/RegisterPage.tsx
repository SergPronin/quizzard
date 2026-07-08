import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useMutation } from '@tanstack/react-query'
import { authApi } from '../api/auth'
import { useAuth } from '../context/AuthContext'
import { ErrorMessage } from '../components/ErrorMessage'

export function RegisterPage() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const { login } = useAuth()
  const navigate = useNavigate()

  const mutation = useMutation({
    mutationFn: () => authApi.register(email, password),
    onSuccess: (data) => {
      login(data.token, data.email)
      navigate('/')
    },
  })

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault()
    mutation.mutate()
  }

  return (
    <div className="auth-card">
      <h1>Регистрация</h1>
      <form onSubmit={handleSubmit}>
        <label>
          Email
          <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
        </label>
        <label>
          Пароль (мин. 8 символов)
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} minLength={8} required />
        </label>
        {mutation.isError && <ErrorMessage error={mutation.error} />}
        <button type="submit" disabled={mutation.isPending}>
          {mutation.isPending ? 'Регистрация...' : 'Зарегистрироваться'}
        </button>
      </form>
      <p className="auth-link">Уже есть аккаунт? <Link to="/login">Войти</Link></p>
    </div>
  )
}
