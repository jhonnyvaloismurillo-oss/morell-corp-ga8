import { useEffect, useState } from 'react'

import {
  BrowserRouter,
  Routes,
  Route,
  Navigate,
  useParams,
} from 'react-router-dom'

import MainLayout from './components/MainLayout'
import ProveedoresPage from './pages/ProveedoresPage'
import LoginPage from './pages/LoginPage'
import ClientesPage from './pages/ClientesPage'
import UsuariosPage from './pages/UsuariosPage'

import {
  consultarSesion,
  cerrarSesion,
} from './services/authService'

import './styles/global.css'

function ModuloProveedores({ administrador }) {
  const { id, accion } = useParams()

  if (!id) {
    return <ProveedoresPage mode="listar" administrador={administrador} />
  }

  if (id === 'nuevo' && !accion) {
    return administrador
      ? <ProveedoresPage mode="nuevo" administrador={administrador} />
      : <Navigate to="/proveedores" replace />
  }

  if (!/^\d+$/.test(id)) {
    return <Navigate to="/proveedores" replace />
  }

  if (accion === 'editar') {
    return administrador
      ? <ProveedoresPage mode="editar" administrador={administrador} />
      : <Navigate to="/proveedores" replace />
  }

  if (accion) {
    return <Navigate to="/proveedores" replace />
  }

  return <ProveedoresPage mode="detalle" administrador={administrador} />
}

export default function App() {
  const [sesion, setSesion] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let activo = true

    consultarSesion()
      .then(datos => {
        if (activo) setSesion(datos)
      })
      .catch(e => {
        if (activo) setError(e.message)
      })
      .finally(() => {
        if (activo) setCargando(false)
      })

    function sesionExpirada() {
      setSesion(null)
    }

    window.addEventListener(
      'sesion-expirada', sesionExpirada
    )

    return () => {
      activo = false
      window.removeEventListener(
        'sesion-expirada', sesionExpirada
      )
    }
  }, [])

  async function salir() {
    try {
      await cerrarSesion()
      setSesion(null)
      setError('')
    } catch (e) {
      setError(e.message)
    }
  }

  if (cargando) {
    return <p>Cargando sistema Morell Corp...</p>
  }

  if (!sesion) {
    return <LoginPage onLogin={datos => {
      setSesion(datos)
      setError('')
    }} />
  }

  const administrador = sesion.roles.includes(
    'ROLE_ADMINISTRADOR'
  )

  const empleado = sesion.roles.includes(
    'ROLE_EMPLEADO'
  )

  const accesoComercial = administrador || empleado

  return (
    <BrowserRouter>
      <MainLayout sesion={sesion} onLogout={salir}>

        {error && <p role="alert">{error}</p>}

        <Routes>
          <Route path="/" element={
            <section>
              <h1>Panel principal</h1>
              <p>Bienvenido, {sesion.usuario}.</p>
              <p>Sistema integrado Morell Corp S.A.S.</p>
            </section>
          } />

          <Route
            path="/proveedores/:id?/:accion?"
            element={
              accesoComercial
                ? <ModuloProveedores administrador={administrador} />
                : <Navigate to="/" replace />
            }
          />


          <Route
            path="/clientes"
            element={
              accesoComercial
                ? <ClientesPage administrador={administrador} />
                : <Navigate to="/" replace />
            }
          />

          <Route
            path="/usuarios"
            element={
              administrador
                ? <UsuariosPage usuarioActual={sesion.usuario} />
                : <Navigate to="/" replace />
            }
          />

          <Route
            path="*"
            element={<Navigate to="/" replace />}
          />
        </Routes>

      </MainLayout>
    </BrowserRouter>
  )
}
