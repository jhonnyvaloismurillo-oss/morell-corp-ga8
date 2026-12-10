import { useState } from 'react'
import { iniciarSesion } from '../services/authService'
import '../styles/login.css'

export default function LoginPage({ onLogin }) {
  const [usuario, setUsuario] = useState('')
  const [contrasena, setContrasena] = useState('')
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(false)

  async function ingresar(evento) {
    evento.preventDefault()
    setError('')
    setCargando(true)

    try {
      const sesion = await iniciarSesion(usuario, contrasena)

      if (!sesion) {
        throw new Error('No fue posible establecer la sesión.')
      }

      setContrasena('')
      onLogin(sesion)
    } catch (e) {
      setError(e.message)
    } finally {
      setCargando(false)
    }
  }

  return (
    <main className="login-screen">
      <section className="login-card">
        <span className="login-brand">MORELL CORP S.A.S.</span>

        <h1>Bienvenido</h1>
        <p>Sistema integrado de gestión empresarial</p>

        <form onSubmit={ingresar}>
          <label htmlFor="login-usuario">Usuario</label>

          <input
            id="login-usuario"
            value={usuario}
            onChange={e => setUsuario(e.target.value)}
            autoComplete="username"
            maxLength={60}
            required
          />

          <label htmlFor="login-clave">Contraseña</label>

          <input
            id="login-clave"
            type="password"
            value={contrasena}
            onChange={e => setContrasena(e.target.value)}
            autoComplete="current-password"
            required
          />

          {error && (
            <p className="login-error" role="alert">
              {error}
            </p>
          )}

          <button type="submit" disabled={cargando}>
            {cargando ? 'Ingresando...' : 'Iniciar sesión'}
          </button>
        </form>

        <footer>
          Morell Corp S.A.S. | Persianas y cortinas
        </footer>
      </section>
    </main>
  )
}
