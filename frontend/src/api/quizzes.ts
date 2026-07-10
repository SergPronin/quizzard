import { apiFetch } from './client'
import type {
  AttemptDetail,
  AttemptSummary,
  QuestionRequest,
  Quiz,
  QuizStats,
  QuizSummary,
} from '../types/api'

export const quizzesApi = {
  list: () => apiFetch<QuizSummary[]>('/api/quizzes'),

  get: (id: number) => apiFetch<Quiz>(`/api/quizzes/${id}`),

  create: (title: string, questions: QuestionRequest[]) =>
    apiFetch<Quiz>('/api/quizzes', {
      method: 'POST',
      body: JSON.stringify({ title, questions }),
    }),

  update: (id: number, title: string, questions: QuestionRequest[]) =>
    apiFetch<Quiz>(`/api/quizzes/${id}`, {
      method: 'PUT',
      body: JSON.stringify({ title, questions }),
    }),

  delete: (id: number) =>
    apiFetch<void>(`/api/quizzes/${id}`, { method: 'DELETE' }),

  stats: (id: number) => apiFetch<QuizStats>(`/api/quizzes/${id}/stats`),

  attempts: (id: number) => apiFetch<AttemptSummary[]>(`/api/quizzes/${id}/attempts`),
}

export const attemptsApi = {
  get: (id: number) => apiFetch<AttemptDetail>(`/api/attempts/${id}`),
}

export const invitationsApi = {
  create: (quizId: number, recipientEmail?: string) =>
    apiFetch<{ token: string; link: string; createdAt: string; emailSent: boolean }>(
      `/api/quizzes/${quizId}/invitations`,
      {
        method: 'POST',
        body: JSON.stringify(recipientEmail ? { recipientEmail } : {}),
      },
    ),
}
