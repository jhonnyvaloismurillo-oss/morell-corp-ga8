// Presenta los proveedores y comunica las acciones al padre.
export default function ProveedorTable({
  proveedores,
  administrador = false,
  onView,
  onEdit,
  onDelete,
}) {
  if (!proveedores.length) {
    return (
      <p className="empty-state">
        No se encontraron proveedores.
      </p>
    )
  }

  return (
    <div className="table-wrapper">
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>NIT</th>
            <th>Razón social</th>
            <th>Contacto</th>
            <th>Estado</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          {proveedores.map((proveedor) => (
            <tr key={proveedor.idProveedor}>
              <td>{proveedor.idProveedor}</td>
              <td>{proveedor.nit}</td>
              <td>{proveedor.razonSocial}</td>
              <td>{proveedor.contacto || '—'}</td>
              <td>
                <span className={
                  proveedor.estado ? 'badge active' : 'badge inactive'
                }>
                  {proveedor.estado ? 'Activo' : 'Inactivo'}
                </span>
              </td>
              <td className="actions">
                <button
                  type="button"
                  onClick={() => onView(proveedor.idProveedor)}
                >
                  Ver
                </button>
                {administrador && (
                  <>
                <button
                  type="button"
                  onClick={() => onEdit(proveedor.idProveedor)}
                >
                  Editar
                </button>
                <button
                  type="button"
                  className="danger"
                  onClick={() => onDelete(proveedor)}
                >
                  Eliminar
                </button>
                  </>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
