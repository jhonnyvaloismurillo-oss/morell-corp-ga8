import { useEffect, useState } from 'react'

import {
  listarUsuarios,
  crearUsuario,
  desactivarUsuario,
} from '../services/usuarioService'

import '../styles/usuarios.css'

const inicial = {
  tipoDocumento: 'CC',
  numeroDocumento: '',
  nombres: '',
  apellidos: '',
  nombreUsuario: '',
  contrasena: '',
  rol: 'EMPLEADO',
}

const campos = [
  ['numeroDocumento', 'Numero de documento', 20],
  ['nombres', 'Nombres', 80],
  ['apellidos', 'Apellidos', 80],
  ['nombreUsuario', 'Nombre de usuario', 60],
  ['contrasena', 'Contrasena', 72],
]

export default function UsuariosPage({ usuarioActual }) {
  const [usuarios, setUsuarios] = useState([])
  const [formulario, setFormulario] = useState(inicial)
  const [mostrar, setMostrar] = useState(false)
  const [busqueda, setBusqueda] = useState('')
  const [mensaje, setMensaje] = useState('')
  const [error, setError] = useState('')
  const [ocupado, setOcupado] = useState(false)

  useEffect(() => {
    let activo = true

    listarUsuarios()
      .then(datos => {
        if (activo) setUsuarios(datos)
      })
      .catch(e => {
        if (activo) setError(e.message)
      })

    return () => {
      activo = false
    }
  }, [])

  async function registrar(evento) {
    evento.preventDefault()
    setOcupado(true)
    setError('')
    setMensaje('')

    try {
      await crearUsuario(formulario)
      setFormulario(inicial)
      setMostrar(false)
      setMensaje('Usuario registrado correctamente.')
      setUsuarios(await listarUsuarios())
    } catch (e) {
      setError(e.message)
    } finally {
      setOcupado(false)
    }
  }

  async function desactivar(usuario) {
    if (!window.confirm(
      `Desactivar la cuenta ${usuario.nombreUsuario}?`
    )) return

    setOcupado(true)
    setError('')
    setMensaje('')

    try {
      await desactivarUsuario(usuario.idUsuario)
      setMensaje('Usuario desactivado correctamente.')
      setUsuarios(await listarUsuarios())
    } catch (e) {
      setError(e.message)
    } finally {
      setOcupado(false)
    }
  }

  const filtrados = usuarios.filter(usuario =>
    [
      usuario.nombreUsuario,
      usuario.numeroDocumento,
      usuario.nombres,
      usuario.apellidos,
      usuario.rol,
    ].join(' ').toLowerCase()
      .includes(busqueda.toLowerCase())
  )

  return (
    <section className="usuarios-modulo">
      <div className="usuarios-cabecera">
        <div>
          <small>GESTION ADMINISTRATIVA</small>
          <h1>Gestion de usuarios</h1>
          <p>Administra las cuentas y roles de Morell Corp.</p>
        </div>

        <button
          type="button"
          onClick={() => {
            setMostrar(!mostrar)
            setFormulario(inicial)
          }}
        >
          {mostrar ? 'Cancelar' : '+ Nuevo usuario'}
        </button>
      </div>

      {mensaje && <p role="status">{mensaje}</p>}
      {error && <p role="alert">{error}</p>}

      {mostrar && (
        <form
          className="usuarios-panel usuarios-formulario"
          onSubmit={registrar}
        >
          <h2>Registrar usuario</h2>

          <label>
            Tipo de documento
            <select
              value={formulario.tipoDocumento}
              onChange={e => setFormulario({
                ...formulario,
                tipoDocumento: e.target.value,
              })}
            >
              <option value="CC">Cedula de ciudadania</option>
              <option value="CE">Cedula de extranjeria</option>
              <option value="PAS">Pasaporte</option>
            </select>
          </label>

          {campos.map(([campo, etiqueta, maximo]) => (
            <label key={campo}>
              {etiqueta}
              <input
                required
                type={campo === 'contrasena' ? 'password' : 'text'}
                autoComplete={
                  campo === 'contrasena'
                    ? 'new-password' : 'off'
                }
                minLength={campo === 'contrasena' ? 12 : 1}
                maxLength={maximo}
                value={formulario[campo]}
                onChange={e => setFormulario({
                  ...formulario,
                  [campo]: e.target.value,
                })}
              />
            </label>
          ))}

          <label>
            Rol
            <select
              value={formulario.rol}
              onChange={e => setFormulario({
                ...formulario,
                rol: e.target.value,
              })}
            >
              <option>ADMINISTRADOR</option>
              <option>EMPLEADO</option>
              <option>CLIENTE</option>
            </select>
          </label>

          <button disabled={ocupado} type="submit">
            Guardar usuario
          </button>
        </form>
      )}

      <div className="usuarios-panel">
        <label>
          Buscar usuario
          <input
            value={busqueda}
            placeholder="Usuario, nombre, documento o rol"
            onChange={e => setBusqueda(e.target.value)}
          />
        </label>

        <p>
          {filtrados.length} de {usuarios.length} usuarios
        </p>

        <div className="usuarios-tabla">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Usuario</th>
                <th>Nombre</th>
                <th>Documento</th>
                <th>Rol</th>
                <th>Estado</th>
                <th>Acciones</th>
              </tr>
            </thead>

            <tbody>
              {filtrados.map(usuario => (
                <tr key={usuario.idUsuario}>
                  <td>{usuario.idUsuario}</td>
                  <td>{usuario.nombreUsuario}</td>
                  <td>
                    {usuario.nombres} {usuario.apellidos}
                  </td>
                  <td>{usuario.numeroDocumento}</td>
                  <td>{usuario.rol}</td>
                  <td>
                    <span className={
                      usuario.estado
                        ? 'usuario-activo'
                        : 'usuario-inactivo'
                    }>
                      {usuario.estado ? 'Activo' : 'Inactivo'}
                    </span>
                  </td>
                  <td>
                    {usuario.estado &&
                      usuario.nombreUsuario !== usuarioActual &&
                      <button
                        className="usuario-desactivar"
                        disabled={ocupado}
                        onClick={() => desactivar(usuario)}
                      >
                        Desactivar
                      </button>
                    }
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </section>
  )
}
