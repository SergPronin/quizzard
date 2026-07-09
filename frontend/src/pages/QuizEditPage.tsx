import { useEffect, useState, type FormEvent } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom'
import { useMutation, useQuery } from '@tanstack/react-query'
import { quizzesApi } from '../api/quizzes'
import type { QuestionRequest } from '../types/api'
import { Loading } from '../components/Loading'
import { ErrorMessage } from '../components/ErrorMessage'

const emptyQuestion = (): QuestionRequest => ({
  text: '',
  options: [
    { text: '', isCorrect: true },
    { text: '', isCorrect: false },
  ],
})

export function QuizEditPage() {
  const { id } = useParams()
  const location = useLocation()
  const isNew = location.pathname.endsWith('/new')
  const quizId = isNew ? null : Number(id)
  const navigate = useNavigate()

  const [title, setTitle] = useState('')
  const [questions, setQuestions] = useState<QuestionRequest[]>([emptyQuestion()])

  const { data, isLoading, isError, error } = useQuery({
    queryKey: ['quiz', quizId],
    queryFn: () => quizzesApi.get(quizId!),
    enabled: !isNew && !!quizId,
  })

  useEffect(() => {
    if (data) {
      setTitle(data.title)
      setQuestions(
        data.questions.map((q) => ({
          text: q.text,
          options: q.options.map((o) => ({ text: o.text, isCorrect: o.isCorrect })),
        })),
      )
    }
  }, [data])

  const saveMutation = useMutation({
    mutationFn: () =>
      isNew
        ? quizzesApi.create(title, questions)
        : quizzesApi.update(quizId!, title, questions),
    onSuccess: () => navigate('/'),
  })

  const deleteMutation = useMutation({
    mutationFn: () => quizzesApi.delete(quizId!),
    onSuccess: () => navigate('/'),
  })

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault()
    saveMutation.mutate()
  }

  const updateQuestion = (qi: number, text: string) => {
    setQuestions((prev) => prev.map((q, i) => (i === qi ? { ...q, text } : q)))
  }

  const updateOption = (qi: number, oi: number, text: string) => {
    setQuestions((prev) =>
      prev.map((q, i) =>
        i === qi
          ? { ...q, options: q.options.map((o, j) => (j === oi ? { ...o, text } : o)) }
          : q,
      ),
    )
  }

  const setCorrect = (qi: number, oi: number) => {
    setQuestions((prev) =>
      prev.map((q, i) =>
        i === qi
          ? { ...q, options: q.options.map((o, j) => ({ ...o, isCorrect: j === oi })) }
          : q,
      ),
    )
  }

  if (!isNew && isLoading) return <Loading />

  return (
    <div>
      <Link to="/">← Назад</Link>
      <h1>{isNew ? 'Новый тест' : 'Редактирование'}</h1>

      {!isNew && isError && <ErrorMessage error={error} />}

      <form onSubmit={handleSubmit} className="quiz-form">
        <label>
          Название
          <input value={title} onChange={(e) => setTitle(e.target.value)} required />
        </label>

        {questions.map((q, qi) => (
          <fieldset key={qi} className="question-block">
            <legend>Вопрос {qi + 1}</legend>
            <input
              value={q.text}
              onChange={(e) => updateQuestion(qi, e.target.value)}
              placeholder="Текст вопроса"
              required
            />
            {q.options.map((o, oi) => (
              <div key={oi} className="option-row">
                <input
                  type="radio"
                  name={`correct-${qi}`}
                  checked={o.isCorrect}
                  onChange={() => setCorrect(qi, oi)}
                />
                <input
                  value={o.text}
                  onChange={(e) => updateOption(qi, oi, e.target.value)}
                  placeholder={`Вариант ${oi + 1}`}
                  required
                />
              </div>
            ))}
            {questions.length > 1 && (
              <button
                type="button"
                className="btn-danger"
                onClick={() => setQuestions((prev) => prev.filter((_, i) => i !== qi))}
              >
                Удалить вопрос
              </button>
            )}
          </fieldset>
        ))}

        <button type="button" onClick={() => setQuestions((prev) => [...prev, emptyQuestion()])}>
          + Добавить вопрос
        </button>

        {(saveMutation.isError || deleteMutation.isError) && (
          <ErrorMessage error={saveMutation.error ?? deleteMutation.error} />
        )}

        <div className="form-actions">
          <button type="submit" className="btn-primary" disabled={saveMutation.isPending}>
            {saveMutation.isPending ? 'Сохранение...' : 'Сохранить'}
          </button>
          {!isNew && (
            <button
              type="button"
              className="btn-danger"
              disabled={deleteMutation.isPending}
              onClick={() => {
                if (confirm('Удалить тест?')) deleteMutation.mutate()
              }}
            >
              {deleteMutation.isPending ? 'Удаление...' : 'Удалить тест'}
            </button>
          )}
        </div>
      </form>
    </div>
  )
}
