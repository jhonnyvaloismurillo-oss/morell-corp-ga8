import { useState } from 'react'
import { validarProveedor } from '../utils/validaciones'

// Campos editables definidos en el contrato REST.
const campos = [
  { nombre: 'nit', etiqueta: 'NIT', max: 20, requerido: true },
  { nombre: 'razonSocial', etiqueta: 'Razón social', max: 120, requerido: true },
  { nombre: 'contacto', etiqueta: 'Contacto', max: 100 },
  { nombre: 'telefono', etiqueta: 'Teléfono', max: 20, tipo: 'tel' },
  { nombre: 'correo', etiqueta: 'Correo electrónico', max: 120, tipo: 'email' },
  { nombre: 'direccion', etiqueta: 'Dirección', max: 180 },
]

// Formulario reutilizable para registro y actualización.
export default function ProveedorForm({
  initialValues = {},
  mode,
  onSubmit,
  onCancel,
  errors = {},
  busy = false,
}) {
  const [valores, setValores] = useState({
    nit: initialValues.nit ?? '',
    razonSocial: initialValues.razonSocial ?? '',
    contacto: initialValues.contacto ?? '',
    telefono: initialValues.telefono ?? '',
    correo: initialValues.correo ?? '',
    direccion: initialValues.direccion ?? '',
    estado: initialValues.estado ?? true,
  })

  const [erroresLocales, setErroresLocales] = useState({})

  function cambiarCampo(event) {
    const { name, value, checked, type } = event.target

    setValores((anterior) => ({
      ...anterior,
      [name]: type === 'checkbox' ? checked : value,
    }))

    setErroresLocales((anterior) => ({
      ...anterior,
      [name]: undefined,
    }))
  }

  function enviarFormulario(event) {
    event.preventDefault()

    if (busy) return

    const validaciones = validarProveedor(valores)
    setErroresLocales(validaciones)

    if (Object.keys(validaciones).length === 0) {
      onSubmit(valores)
    }
  }

  return (
    <section className="card">
      <h2>
        {mode === 'editar'
          ? 'Editar proveedor'
          : 'Registrar proveedor'}
      </h2>

      <p>Los campos marcados con * son obligatorios.</p>

      <form onSubmit={enviarFormulario} noValidate>
        <fieldset disabled={busy}>
          <div className="form-grid">
            {campos.map((campo) => {
              const error =
                erroresLocales[campo.nombre] || errors[campo.nombre]

              return (
                <div className="form-field" key={campo.nombre}>
                  <label htmlFor={campo.nombre}>
                    {campo.etiqueta}
                    {campo.requerido ? ' *' : ''}
                  </label>

                  <input
                    id={campo.nombre}
                    name={campo.nombre}
                    type={campo.tipo || 'text'}
                    maxLength={campo.max}
                    required={campo.requerido}
                    value={valores[campo.nombre]}
                    onChange={cambiarCampo}
                    aria-invalid={Boolean(error)}
                    aria-describedby={
                      error ? `${campo.nombre}-error` : undefined
                    }
                  />

                  {error && (
                    <small
                      className="field-error"
                      id={`${campo.nombre}-error`}
                    >
                      {error}
                    </small>
                  )}
                </div>
              )
            })}
          </div>

          <label className="checkbox">
            <input
              type="checkbox"
              name="estado"
              checked={valores.estado}
              onChange={cambiarCampo}
            />
            Proveedor activo
          </label>

          <div className="form-actions">
            <button type="submit" className="primary">
              {busy ? 'Guardando...' : 'Guardar proveedor'}
            </button>

            <button type="button" onClick={onCancel}>
              Cancelar
            </button>
          </div>
        </fieldset>
      </form>
    </section>
  )
}
