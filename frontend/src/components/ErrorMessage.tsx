import { ApiError } from '../api/client'

interface ErrorMessageProps {
  error: unknown
}

export function ErrorMessage({ error }: ErrorMessageProps) {
  if (error instanceof ApiError) {
    return (
      <div className="error-box">
        <p>{error.message}</p>
        {error.errors && (
          <ul>
            {Object.entries(error.errors).map(([field, msg]) => (
              <li key={field}>{msg}</li>
            ))}
          </ul>
        )}
      </div>
    )
  }
  if (error instanceof Error) {
    return <div className="error-box"><p>{error.message}</p></div>
  }
  return <div className="error-box"><p>Неизвестная ошибка</p></div>
}
