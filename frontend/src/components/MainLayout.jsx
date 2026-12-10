import Navbar from './Navbar'

export default function MainLayout({
  children,
  sesion,
  onLogout,
}) {
  return (
    <>
      <Navbar
        sesion={sesion}
        onLogout={onLogout}
      />

      <main className="container">
        {children}
      </main>

      <footer className="footer">
        Morell Corp S.A.S. | Sistema integrado
      </footer>
    </>
  )
}
