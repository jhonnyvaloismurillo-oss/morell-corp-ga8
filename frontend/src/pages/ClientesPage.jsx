import { useEffect, useState } from 'react'

import {
  listarClientes,
  crearCliente,
  actualizarCliente,
  desactivarCliente,
} from '../services/clienteService'

import '../styles/clientes.css'

const formularioInicial = {
  tipoDocumento: '',
  numeroDocumento: '',
  nombres: '',
  apellidos: '',
  telefono: '',
  correo: '',
  direccion: '',
  preferencias: '',
  estado: true,
}

const campos = [
  ['tipoDocumento', 'Tipo de documento', 20, true],
  ['numeroDocumento', 'Número de documento', 20, true],
  ['nombres', 'Nombres', 80, true],
  ['apellidos', 'Apellidos', 80, true],
  ['telefono', 'Teléfono', 20, false],
  ['correo', 'Correo electrónico', 120, false],
  ['direccion', 'Dirección', 180, false],
  ['preferencias', 'Preferencias', 300, false],
]

export default function ClientesPage({ administrador }) {
  const [clientes, setClientes] = useState([])
  const [formulario, setFormulario] = useState(formularioInicial)
  const [editando, setEditando] = useState(null)
  const [mostrarFormulario, setMostrarFormulario] = useState(false)
  const [busqueda, setBusqueda] = useState('')
  const [error, setError] = useState('')
  const [mensaje, setMensaje] = useState('')
  const [cargando, setCargando] = useState(true)
  const [guardando, setGuardando] = useState(false)

  async function cargar() {
    setCargando(true)

    try {
      setClientes(await listarClientes())
    } catch (e) {
      setError(e.message)
    } finally {
      setCargando(false)
    }
  }

  useEffect(() => {
    let vigente = true

    listarClientes()
      .then(datos => {
        if (vigente) setClientes(datos)
      })
      .catch(error => {
        if (vigente) setError(error.message)
      })
      .finally(() => {
        if (vigente) setCargando(false)
      })

    return () => {
      vigente = false
    }
  }, [])

  function nuevo() {
    setFormulario({ ...formularioInicial })
    setEditando(null)
    setMostrarFormulario(true)
    setError('')
    setMensaje('')
  }

  function editar(cliente) {
    const persona = cliente.persona

    setFormulario({
      tipoDocumento: persona.tipoDocumento || '',
      numeroDocumento: persona.numeroDocumento || '',
      nombres: persona.nombres || '',
      apellidos: persona.apellidos || '',
      telefono: persona.telefono || '',
      correo: persona.correo || '',
      direccion: persona.direccion || '',
      preferencias: cliente.preferencias || '',
      estado: cliente.estado,
    })

    setEditando(cliente.idCliente)
    setMostrarFormulario(true)
    setError('')
    setMensaje('')
  }

  async function guardar(evento) {
    evento.preventDefault()
    setGuardando(true)
    setError('')
    setMensaje('')

    try {
      if (editando !== null) {
        await actualizarCliente(editando, formulario)
        setMensaje('Cliente actualizado correctamente.')
      } else {
        await crearCliente(formulario)
        setMensaje('Cliente registrado correctamente.')
      }

      setMostrarFormulario(false)
      await cargar()
    } catch (e) {
      setError(e.message)
    } finally {
      setGuardando(false)
    }
  }

  async function desactivar(cliente) {
    if (!window.confirm('¿Deseas desactivar este cliente?')) {
      return
    }

    setError('')
    setMensaje('')

    try {
      await desactivarCliente(cliente.idCliente)
      setMensaje('Cliente desactivado correctamente.')
      await cargar()
    } catch (e) {
      setError(e.message)
    }
  }

  const filtrados = clientes.filter(cliente => {
    const texto = [
      cliente.persona.nombres,
      cliente.persona.apellidos,
      cliente.persona.numeroDocumento,
      cliente.persona.correo,
    ].join(' ').toLowerCase()

    return texto.includes(busqueda.toLowerCase())
  })

  return (
    <section className="clientes-modulo">

      <header className="clientes-header">
        <div>
          <small>GESTIÓN COMERCIAL</small>
          <h1>Gestión de clientes</h1>
          <p>Consulta y administra los clientes de Morell Corp.</p>
        </div>

        <button type="button" onClick={nuevo}>
          + Nuevo cliente
        </button>
      </header>

      {error && <p className="cliente-error" role="alert">{error}</p>}
      {mensaje && <p className="cliente-exito" role="status">{mensaje}</p>}

      {mostrarFormulario && (
        <form className="cliente-card" onSubmit={guardar}>

          <h2>{editando !== null ? 'Editar cliente' : 'Registrar cliente'}</h2>

          <div className="cliente-grid">
            {campos.map(([nombre, etiqueta, longitud, requerido]) => (
              <label key={nombre}>
                {etiqueta}

                <input
                  type={nombre === 'correo' ? 'email' : 'text'}
                  value={formulario[nombre]}
                  maxLength={longitud}
                  required={requerido}
                  readOnly={
                    nombre === 'numeroDocumento' &&
                    editando !== null
                  }
                  onChange={e => setFormulario({
                    ...formulario,
                    [nombre]: e.target.value,
                  })}
                />
              </label>
            ))}
          </div>

          {administrador && (
            <label className="cliente-estado">
              <input
                type="checkbox"
                checked={formulario.estado}
                onChange={e => setFormulario({
                  ...formulario,
                  estado: e.target.checked,
                })}
              />
              Cliente activo
            </label>
          )}

          <div className="cliente-acciones">
            <button type="submit" disabled={guardando}>
              {guardando ? 'Guardando...' : 'Guardar cliente'}
            </button>

            <button
              type="button"
              onClick={() => setMostrarFormulario(false)}
            >
              Cancelar
            </button>
          </div>
        </form>
      )}

      <div className="cliente-card">

        <label>
          Buscar cliente
          <input
            value={busqueda}
            placeholder="Nombre, documento o correo"
            onChange={e => setBusqueda(e.target.value)}
          />
        </label>

        <p>{filtrados.length} de {clientes.length} clientes</p>

        {cargando ? <p>Cargando clientes...</p> : (
          <div className="cliente-tabla">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Documento</th>
                  <th>Cliente</th>
                  <th>Teléfono</th>
                  <th>Correo</th>
                  <th>Estado</th>
                  <th>Acciones</th>
                </tr>
              </thead>

              <tbody>
                {filtrados.map(cliente => (
                  <tr key={cliente.idCliente}>
                    <td>{cliente.idCliente}</td>
                    <td>{cliente.persona.numeroDocumento}</td>
                    <td>
                      {cliente.persona.nombres} {cliente.persona.apellidos}
                    </td>
                    <td>{cliente.persona.telefono || '—'}</td>
                    <td>{cliente.persona.correo || '—'}</td>
                    <td>
                      <span className={cliente.estado
                        ? 'estado-activo'
                        : 'estado-inactivo'}>
                        {cliente.estado ? 'Activo' : 'Inactivo'}
                      </span>
                    </td>
                    <td>
                      <button onClick={() => editar(cliente)}>
                        Editar
                      </button>

                      {administrador && cliente.estado && (
                        <button onClick={() => desactivar(cliente)}>
                          Desactivar
                        </button>
                      )}
                    </td>
                  </tr>
                ))}

                {filtrados.length === 0 && (
                  <tr>
                    <td colSpan={7}>No se encontraron clientes.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </section>
  )
}
