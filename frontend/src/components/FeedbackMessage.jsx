// Presenta mensajes de éxito, error o advertencia.
export default function FeedbackMessage({
  type,
  message,
  onDismiss,
}) {
  if (!message) return null

  return (
    <div
      className={`feedback ${type}`}
      role={type === 'error' ? 'alert' : 'status'}
    >
      <span>{message}</span>
      <button
        type="button"
        onClick={onDismiss}
        aria-label="Cerrar mensaje"
      >
        ×
      </button>
    </div>
  )
}
