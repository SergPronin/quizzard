import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { useMutation } from '@tanstack/react-query'
import { invitationsApi } from '../api/quizzes'
import { ErrorMessage } from '../components/ErrorMessage'

export function InvitePage() {
  const { id } = useParams()
  const quizId = Number(id)
  const [copied, setCopied] = useState(false)

  const mutation = useMutation({
    mutationFn: () => invitationsApi.create(quizId),
  })

  const copyLink = async (link: string) => {
    await navigator.clipboard.writeText(link)
    setCopied(true)
    setTimeout(() => setCopied(false), 2000)
  }

  return (
    <div>
      <Link to="/">← Назад</Link>
      <h1>Приглашение</h1>
      <p>Создайте одноразовую ссылку для прохождения теста.</p>

      <button
        type="button"
        className="btn-primary"
        disabled={mutation.isPending}
        onClick={() => mutation.mutate()}
      >
        {mutation.isPending ? 'Создание...' : 'Создать ссылку'}
      </button>

      {mutation.isError && <ErrorMessage error={mutation.error} />}

      {mutation.data && (
        <div className="invite-result">
          <p><strong>Ссылка:</strong></p>
          <code>{mutation.data.link}</code>
          <button type="button" onClick={() => copyLink(mutation.data.link)}>
            {copied ? 'Скопировано!' : 'Копировать'}
          </button>
          <p className="hint">Ссылка одноразовая — после прохождения перестанет работать.</p>
        </div>
      )}
    </div>
  )
}
