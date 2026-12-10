// Informa al usuario cuando existe una petición pendiente.
export default function LoadingIndicator({ active }) {
  if (!active) return null

  return (
    <div className="loading" role="status">
      Cargando información...
    </div>
  )
}
