import { apiFetch } from './client'
import type { AttemptResult, InvitationPreview } from '../types/api'

export const publicApi = {
  getInvitation: (token: string) =>
    apiFetch<InvitationPreview>(`/api/public/invitations/${token}`, {}, false),

  submit: (
    token: string,
    participantName: string,
    participantEmail: string | undefined,
    answers: { questionId: number; selectedOptionId: number }[],
  ) =>
    apiFetch<AttemptResult>(`/api/public/invitations/${token}/submit`, {
      method: 'POST',
      body: JSON.stringify({ participantName, participantEmail, answers }),
    }, false),

  getResult: (resultToken: string) =>
    apiFetch<AttemptResult>(`/api/public/results/${resultToken}`, {}, false),
}
