
// Muestra los ocho campos del proveedor sin permitir edición.
export default function ProveedorDetail({ proveedor, onClose }) {
  const campos = [
    ['Identificador', proveedor.idProveedor],
    ['NIT', proveedor.nit],
    ['Razón social', proveedor.razonSocial],
    ['Contacto', proveedor.contacto],
    ['Teléfono', proveedor.telefono],
    ['Correo electrónico', proveedor.correo],
    ['Dirección', proveedor.direccion],
    ['Estado', proveedor.estado ? 'Activo' : 'Inactivo'],
  ]

  return (
    <section className="card">
      <h2>Detalle del proveedor</h2>

      <dl className="detail-grid">
        {campos.map(([etiqueta, valor]) => (
          <div key={etiqueta}>
            <dt>{etiqueta}</dt>
            <dd>{valor ?? '—'}</dd>
          </div>
        ))}
      </dl>

      <button type="button" onClick={onClose}>
        Volver al listado
      </button>
    </section>
  )
}
