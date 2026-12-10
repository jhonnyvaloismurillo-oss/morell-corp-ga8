// Búsqueda local por NIT o razón social.
export default function ProveedorSearch({ value, onChange }) {
  return (
    <div className="search">
      <label htmlFor="buscarProveedor">
        Buscar proveedor
      </label>
      <input
        id="buscarProveedor"
        type="search"
        placeholder="Escribe el NIT o la razón social"
        value={value}
        onChange={(event) => onChange(event.target.value)}
      />
    </div>
  )
}
