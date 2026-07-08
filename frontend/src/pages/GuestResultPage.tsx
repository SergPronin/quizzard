import { useParams } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { publicApi } from '../api/public'
import { Loading } from '../components/Loading'
import { ErrorMessage } from '../components/ErrorMessage'

export function GuestResultPage() {
  const { resultToken } = useParams()

  const { data, isLoading, isError, error } = useQuery({
    queryKey: ['result', resultToken],
    queryFn: () => publicApi.getResult(resultToken!),
    enabled: !!resultToken,
  })

  if (isLoading) return <Loading text="Загрузка результата..." />

  if (isError) return <ErrorMessage error={error} />

  const percent = Math.round((data!.correctCount / data!.totalCount) * 100)

  return (
    <div className="result-page">
      <h1>Результат</h1>
      <p className="quiz-title">{data!.quizTitle}</p>
      <p className="score">{data!.correctCount} из {data!.totalCount} ({percent}%)</p>

      <div className="answers-list">
        {data!.answers.map((a) => (
          <div key={a.questionId} className={`answer-card ${a.isCorrect ? 'correct' : 'wrong'}`}>
            <p className="question">{a.questionText}</p>
            <p>Ваш ответ: {a.selectedOptionText}</p>
            {!a.isCorrect && <p className="correct-answer">Правильно: {a.correctOptionText}</p>}
          </div>
        ))}
      </div>
    </div>
  )
}
