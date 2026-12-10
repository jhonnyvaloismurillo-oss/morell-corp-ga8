import { NavLink } from 'react-router-dom'

export default function Navbar({ sesion, onLogout }) {
  const roles = sesion.roles

  const accesoComercial =
    roles.includes('ROLE_ADMINISTRADOR') ||
    roles.includes('ROLE_EMPLEADO')

  return (
    <nav className="navbar"
         aria-label="Navegación principal">

      <div className="brand">Morell Corp S.A.S.</div>

      <NavLink to="/">Inicio</NavLink>

      {accesoComercial && (
        <NavLink to="/proveedores">
          Proveedores
        </NavLink>
      )}

      {accesoComercial && (
        <NavLink to="/clientes">Clientes</NavLink>
      )}

      {roles.includes('ROLE_ADMINISTRADOR') && (
        <NavLink to="/usuarios">
          Usuarios
        </NavLink>
      )}


      <div className="usuario-nav">
        <span>{sesion.usuario}</span>

        <small>
          {roles.map(rol =>
            rol.replace('ROLE_', '')
          ).join(', ')}
        </small>
      </div>

      <button type="button" onClick={onLogout}>
        Cerrar sesión
      </button>

    </nav>
  )
}
