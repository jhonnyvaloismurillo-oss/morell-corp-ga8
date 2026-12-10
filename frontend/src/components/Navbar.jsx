import { NavLink } from 'react-router-dom'

// Navegación principal del módulo de proveedores.
export default function Navbar() {
  return (
    <nav className="navbar" aria-label="Navegación principal">
      <div className="brand">Morell Corp S.A.S.</div>
      <NavLink to="/proveedores">
        Proveedores
      </NavLink>
    </nav>
  )
}
