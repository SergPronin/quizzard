import { Link, useParams } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { quizzesApi } from '../api/quizzes'
import { Loading } from '../components/Loading'
import { ErrorMessage } from '../components/ErrorMessage'

export function QuizResultsPage() {
  const { id } = useParams()
  const quizId = Number(id)

  const statsQuery = useQuery({
    queryKey: ['quiz-stats', quizId],
    queryFn: () => quizzesApi.stats(quizId),
  })

  const attemptsQuery = useQuery({
    queryKey: ['quiz-attempts', quizId],
    queryFn: () => quizzesApi.attempts(quizId),
  })

  if (statsQuery.isLoading || attemptsQuery.isLoading) {
    return <Loading text="Загрузка результатов..." />
  }

  return (
    <div>
      <Link to="/">← Назад</Link>
      <h1>Результаты: {statsQuery.data?.title}</h1>

      {(statsQuery.isError || attemptsQuery.isError) && (
        <ErrorMessage error={statsQuery.error ?? attemptsQuery.error} />
      )}

      {statsQuery.data && (
        <div className="stats-box">
          <p>Прохождений: <strong>{statsQuery.data.totalAttempts}</strong></p>
          <p>Средний балл: <strong>{statsQuery.data.averageScorePercent}%</strong></p>
        </div>
      )}

      {attemptsQuery.data?.length === 0 && (
        <p className="empty">Пока никто не прошёл этот тест.</p>
      )}

      <table className="attempts-table">
        <thead>
          <tr>
            <th>Участник</th>
            <th>Email</th>
            <th>Балл</th>
            <th>Дата</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {attemptsQuery.data?.map((a) => (
            <tr key={a.attemptId}>
              <td>{a.participantName}</td>
              <td>{a.participantEmail ?? '—'}</td>
              <td>{a.correctCount}/{a.totalCount}</td>
              <td>{new Date(a.completedAt).toLocaleString('ru')}</td>
              <td>
                <Link to={`/attempts/${a.attemptId}`}>Детали</Link>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
