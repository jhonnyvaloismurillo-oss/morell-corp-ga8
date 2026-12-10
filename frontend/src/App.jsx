import {
  BrowserRouter,
  Routes,
  Route,
  Navigate,
  useParams,
} from 'react-router-dom'

import MainLayout from './components/MainLayout'
import ProveedoresPage from './pages/ProveedoresPage'
import './styles/global.css'

// Determina la operación correspondiente a la URL.
function ModuloProveedores() {
  const { id, accion } = useParams()

  if (!id) {
    return <ProveedoresPage mode="listar" />
  }

  if (id === 'nuevo' && !accion) {
    return <ProveedoresPage mode="nuevo" />
  }

  if (!/^\d+$/.test(id)) {
    return <Navigate to="/proveedores" replace />
  }

  if (accion === 'editar') {
    return <ProveedoresPage mode="editar" />
  }

  if (accion) {
    return <Navigate to="/proveedores" replace />
  }

  return <ProveedoresPage mode="detalle" />
}

// Componente raíz y navegación de la aplicación.
export default function App() {
  return (
    <BrowserRouter>
      <MainLayout>
        <Routes>
          <Route
            path="/"
            element={<Navigate to="/proveedores" replace />}
          />

          <Route
            path="/proveedores/:id?/:accion?"
            element={<ModuloProveedores />}
          />

          <Route
            path="*"
            element={<Navigate to="/proveedores" replace />}
          />
        </Routes>
      </MainLayout>
    </BrowserRouter>
  )
}
