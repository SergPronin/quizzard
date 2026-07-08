import { Link, useParams } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { attemptsApi } from '../api/quizzes'
import { Loading } from '../components/Loading'
import { ErrorMessage } from '../components/ErrorMessage'

export function AttemptDetailPage() {
  const { id } = useParams()
  const attemptId = Number(id)

  const { data, isLoading, isError, error } = useQuery({
    queryKey: ['attempt', attemptId],
    queryFn: () => attemptsApi.get(attemptId),
  })

  if (isLoading) return <Loading />

  if (isError) return <ErrorMessage error={error} />

  return (
    <div>
      <Link to={`/quizzes/${data!.quizId}/results`}>← К результатам</Link>
      <h1>Детали попытки</h1>
      <p><strong>{data!.participantName}</strong> — {data!.correctCount}/{data!.totalCount}</p>

      <div className="answers-list">
        {data!.answers.map((a) => (
          <div key={a.questionId} className={`answer-card ${a.isCorrect ? 'correct' : 'wrong'}`}>
            <p className="question">{a.questionText}</p>
            <p>Ответ: {a.selectedOptionText}</p>
            {!a.isCorrect && <p className="correct-answer">Правильно: {a.correctOptionText}</p>}
          </div>
        ))}
      </div>
    </div>
  )
}
