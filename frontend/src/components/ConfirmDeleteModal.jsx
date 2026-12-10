import { useEffect, useRef } from 'react'

// Solicita confirmación antes de eliminar un proveedor.
export default function ConfirmDeleteModal({
  proveedor,
  onConfirm,
  onCancel,
  busy,
}) {
  const dialogRef = useRef(null)

  useEffect(() => {
    const dialog = dialogRef.current
    dialog.showModal()

    return () => {
      dialog.close()
    }
  }, [])

  return (
    <dialog
      ref={dialogRef}
      className="modal"
      aria-labelledby="delete-title"
      onCancel={(event) => {
        event.preventDefault()
        if (!busy) onCancel()
      }}
    >
      <h2 id="delete-title">Confirmar eliminación</h2>

      <p>¿Deseas eliminar el siguiente proveedor?</p>

      <p><strong>{proveedor.razonSocial}</strong></p>
      <p>NIT: {proveedor.nit}</p>

      <p>Esta acción no se puede deshacer.</p>

      <div className="form-actions">
        <button
          type="button"
          className="danger"
          disabled={busy}
          onClick={onConfirm}
        >
          {busy ? 'Eliminando...' : 'Confirmar eliminación'}
        </button>

        <button
          type="button"
          autoFocus
          disabled={busy}
          onClick={onCancel}
        >
          Cancelar
        </button>
      </div>
    </dialog>
  )
}
