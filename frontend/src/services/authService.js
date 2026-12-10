export async function obtenerCsrf() {
  const respuesta = await fetch('/api/auth/csrf', {
    credentials: 'same-origin',
  })

  if (!respuesta.ok) {
    throw new Error('No fue posible conectar con el servidor.')
  }

  return respuesta.json()
}

export async function iniciarSesion(usuario, contrasena) {
  const csrf = await obtenerCsrf()

  const respuesta = await fetch('/api/auth/login', {
    method: 'POST',
    credentials: 'same-origin',
    headers: {
      [csrf.headerName]: csrf.token,
    },
    body: new URLSearchParams({
      usuario,
      contrasena,
    }),
  })

  if (!respuesta.ok) {
    throw new Error(
      respuesta.status === 401
        ? 'Usuario o contraseña incorrectos.'
        : 'No fue posible iniciar sesión.'
    )
  }

  return consultarSesion()
}

export async function consultarSesion() {
  const respuesta = await fetch('/api/auth/me', {
    credentials: 'same-origin',
  })

  if (respuesta.status === 401) return null

  if (!respuesta.ok) {
    throw new Error('No fue posible consultar la sesión.')
  }

  return respuesta.json()
}

export async function cerrarSesion() {
  const csrf = await obtenerCsrf()

  const respuesta = await fetch('/api/auth/logout', {
    method: 'POST',
    credentials: 'same-origin',
    headers: {
      [csrf.headerName]: csrf.token,
    },
  })

  if (!respuesta.ok) {
    throw new Error('No fue posible cerrar la sesión.')
  }
}
