import { Link } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { quizzesApi } from '../api/quizzes'
import { Loading } from '../components/Loading'
import { ErrorMessage } from '../components/ErrorMessage'

export function DashboardPage() {
  const { data, isLoading, isError, error, refetch, isFetching } = useQuery({
    queryKey: ['quizzes'],
    queryFn: quizzesApi.list,
  })

  if (isLoading) return <Loading text="Загрузка тестов..." />

  return (
    <div>
      <div className="page-header">
        <h1>Мои тесты</h1>
        <Link to="/quizzes/new" className="btn-primary">+ Создать тест</Link>
      </div>

      {isFetching && !isLoading && <p className="status-hint">Обновление...</p>}
      {isError && <ErrorMessage error={error} />}

      {!isError && data?.length === 0 && (
        <p className="empty">У вас пока нет тестов. Создайте первый!</p>
      )}

      <div className="quiz-grid">
        {data?.map((quiz) => (
          <div key={quiz.id} className="quiz-card">
            <h3>{quiz.title}</h3>
            <p className="meta">{quiz.questionCount} вопросов</p>
            <div className="card-actions">
              <Link to={`/quizzes/${quiz.id}/edit`}>Редактировать</Link>
              <Link to={`/quizzes/${quiz.id}/results`}>Результаты</Link>
              <Link to={`/quizzes/${quiz.id}/invite`}>Приглашение</Link>
            </div>
          </div>
        ))}
      </div>

      {isError && (
        <button type="button" onClick={() => refetch()}>Повторить</button>
      )}
    </div>
  )
}
