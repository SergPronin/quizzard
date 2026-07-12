import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { AuthProvider } from './context/AuthContext'
import { Layout } from './components/Layout'
import { GuestRoute } from './components/GuestRoute'
import { ProtectedRoute } from './components/ProtectedRoute'
import { LoginPage } from './pages/LoginPage'
import { RegisterPage } from './pages/RegisterPage'
import { DashboardPage } from './pages/DashboardPage'
import { QuizEditPage } from './pages/QuizEditPage'
import { InvitePage } from './pages/InvitePage'
import { QuizResultsPage } from './pages/QuizResultsPage'
import { AttemptDetailPage } from './pages/AttemptDetailPage'
import { TakeQuizPage } from './pages/TakeQuizPage'
import { GuestResultPage } from './pages/GuestResultPage'

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/take/:token" element={<TakeQuizPage />} />
          <Route path="/result/:resultToken" element={<GuestResultPage />} />

          <Route element={<Layout />}>
            <Route element={<GuestRoute />}>
              <Route path="/login" element={<LoginPage />} />
              <Route path="/register" element={<RegisterPage />} />
            </Route>

            <Route element={<ProtectedRoute />}>
              <Route path="/" element={<DashboardPage />} />
              <Route path="/quizzes/new" element={<QuizEditPage />} />
              <Route path="/quizzes/:id/edit" element={<QuizEditPage />} />
              <Route path="/quizzes/:id/invite" element={<InvitePage />} />
              <Route path="/quizzes/:id/results" element={<QuizResultsPage />} />
              <Route path="/attempts/:id" element={<AttemptDetailPage />} />
            </Route>

            <Route path="*" element={<Navigate to="/" replace />} />
          </Route>
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  )
}
