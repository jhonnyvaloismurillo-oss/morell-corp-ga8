import Navbar from './Navbar'

// Estructura general compartida por la aplicación.
export default function MainLayout({ children }) {
  return (
    <>
      <Navbar />
      <main className="container">
        {children}
      </main>
      <footer className="footer">
        Morell Corp S.A.S. | Gestión de proveedores
      </footer>
    </>
  )
}
