export function Loading({ text = 'Загрузка...' }: { text?: string }) {
  return (
    <div className="loading">
      <div className="spinner" />
      <p>{text}</p>
    </div>
  )
}
