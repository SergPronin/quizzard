import { Link, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export function Layout() {
  const { email, logout, isAuthenticated } = useAuth()
  const navigate = useNavigate()

  return (
    <div className="app">
      <header className="header">
        <Link to="/" className="logo">Quizzard</Link>
        {isAuthenticated && (
          <div className="header-right">
            <span className="user-email">{email}</span>
            <button type="button" onClick={() => { logout(); navigate('/login') }}>
              Выйти
            </button>
          </div>
        )}
      </header>
      <main className="main">
        <Outlet />
      </main>
    </div>
  )
}
