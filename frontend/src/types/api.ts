export interface ErrorResponse {
  message: string
  errors?: Record<string, string>
}

export interface AuthResponse {
  token: string
  email: string
}

export interface AnswerOptionRequest {
  text: string
  isCorrect: boolean
}

export interface QuestionRequest {
  text: string
  options: AnswerOptionRequest[]
}

export interface QuizSummary {
  id: number
  title: string
  createdAt: string
  updatedAt: string
  questionCount: number
}

export interface AnswerOption {
  id: number
  text: string
  isCorrect: boolean
  sortOrder: number
}

export interface Question {
  id: number
  text: string
  sortOrder: number
  options: AnswerOption[]
}

export interface Quiz {
  id: number
  title: string
  createdAt: string
  updatedAt: string
  questions: Question[]
}

export interface Invitation {
  token: string
  link: string
  createdAt: string
}

export interface PublicOption {
  id: number
  text: string
  sortOrder: number
}

export interface PublicQuestion {
  id: number
  text: string
  sortOrder: number
  options: PublicOption[]
}

export interface InvitationPreview {
  token: string
  quiz: {
    title: string
    questions: PublicQuestion[]
  }
}

export interface SubmitAnswer {
  questionId: number
  selectedOptionId: number
}

export interface AttemptAnswerResult {
  questionId: number
  questionText: string
  selectedOptionId: number
  selectedOptionText: string
  correctOptionId: number
  correctOptionText: string
  isCorrect: boolean
}

export interface AttemptResult {
  resultToken: string
  quizTitle: string
  participantName: string
  participantEmail: string | null
  correctCount: number
  totalCount: number
  completedAt: string
  answers: AttemptAnswerResult[]
}

export interface AttemptDetail extends AttemptResult {
  attemptId: number
  quizId: number
}

export interface AttemptSummary {
  attemptId: number
  participantName: string
  participantEmail: string | null
  correctCount: number
  totalCount: number
  completedAt: string
}

export interface QuizStats {
  quizId: number
  title: string
  totalAttempts: number
  averageScorePercent: number
}
