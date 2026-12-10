async function solicitar(ruta, metodo = 'GET', datos) {
  const headers = {}

  if (metodo !== 'GET') {
    const respuesta = await fetch('/api/auth/csrf', {
      credentials: 'same-origin',
    })

    if (!respuesta.ok) {
      throw new Error('No se pudo validar la sesion')
    }

    const csrf = await respuesta.json()
    headers[csrf.headerName] = csrf.token
  }

  if (datos) {
    headers['Content-Type'] = 'application/json'
  }

  const respuesta = await fetch(ruta, {
    method: metodo,
    credentials: 'same-origin',
    headers,
    body: datos ? JSON.stringify(datos) : undefined,
  })

  if (respuesta.status === 401) {
    window.dispatchEvent(new Event('sesion-expirada'))
    throw new Error('La sesion ha finalizado')
  }

  if (!respuesta.ok) {
    const mensajes = {
      400: 'Verifique los datos ingresados.',
      403: 'No tiene permiso para esta operacion.',
      404: 'Usuario no encontrado.',
      409: 'El usuario o documento ya existe o no coincide.',
    }

    throw new Error(
      mensajes[respuesta.status] || 'Error al procesar la solicitud.'
    )
  }

  if (respuesta.status === 204) return null

  return respuesta.json()
}

export const listarUsuarios = () =>
  solicitar('/api/usuarios')

export const crearUsuario = datos =>
  solicitar('/api/usuarios', 'POST', datos)

export const desactivarUsuario = id =>
  solicitar(`/api/usuarios/${id}`, 'DELETE')
