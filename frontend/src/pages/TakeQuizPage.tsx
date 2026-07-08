import { useState, type FormEvent } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { useMutation, useQuery } from '@tanstack/react-query'
import { publicApi } from '../api/public'
import { Loading } from '../components/Loading'
import { ErrorMessage } from '../components/ErrorMessage'

export function TakeQuizPage() {
  const { token } = useParams()
  const navigate = useNavigate()
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [answers, setAnswers] = useState<Record<number, number>>({})

  const { data, isLoading, isError, error } = useQuery({
    queryKey: ['invitation', token],
    queryFn: () => publicApi.getInvitation(token!),
    enabled: !!token,
  })

  const submitMutation = useMutation({
    mutationFn: () =>
      publicApi.submit(
        token!,
        name,
        email || undefined,
        Object.entries(answers).map(([questionId, selectedOptionId]) => ({
          questionId: Number(questionId),
          selectedOptionId,
        })),
      ),
    onSuccess: (result) => navigate(`/result/${result.resultToken}`),
  })

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault()
    submitMutation.mutate()
  }

  if (isLoading) return <Loading text="Загрузка теста..." />

  if (isError) return <ErrorMessage error={error} />

  const allAnswered = data!.quiz.questions.every((q) => answers[q.id] !== undefined)

  return (
    <div className="take-quiz">
      <h1>{data!.quiz.title}</h1>

      <form onSubmit={handleSubmit}>
        <label>
          Ваше имя
          <input value={name} onChange={(e) => setName(e.target.value)} required />
        </label>
        <label>
          Email (необязательно)
          <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} />
        </label>

        {data!.quiz.questions.map((q, i) => (
          <fieldset key={q.id} className="question-block">
            <legend>{i + 1}. {q.text}</legend>
            {q.options.map((o) => (
              <label key={o.id} className="option-label">
                <input
                  type="radio"
                  name={`q-${q.id}`}
                  checked={answers[q.id] === o.id}
                  onChange={() => setAnswers((prev) => ({ ...prev, [q.id]: o.id }))}
                  required
                />
                {o.text}
              </label>
            ))}
          </fieldset>
        ))}

        {submitMutation.isError && <ErrorMessage error={submitMutation.error} />}

        <button
          type="submit"
          className="btn-primary"
          disabled={submitMutation.isPending || !allAnswered}
        >
          {submitMutation.isPending ? 'Отправка...' : 'Отправить ответы'}
        </button>
      </form>
    </div>
  )
}
