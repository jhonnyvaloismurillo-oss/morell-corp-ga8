import { obtenerCsrf } from './authService'

const API_URL = '/api/clientes'

async function solicitar(ruta = '', opciones = {}) {
  const metodo = (opciones.method || 'GET').toUpperCase()

  const headers = {
    'Content-Type': 'application/json',
    ...opciones.headers,
  }

  if (!['GET', 'HEAD', 'OPTIONS'].includes(metodo)) {
    const csrf = await obtenerCsrf()
    headers[csrf.headerName] = csrf.token
  }

  const respuesta = await fetch(`${API_URL}${ruta}`, {
    ...opciones,
    credentials: 'same-origin',
    headers,
  })

  if (respuesta.status === 204) return null

  const datos = await respuesta.json().catch(() => null)

  if (respuesta.status === 401) {
    window.dispatchEvent(new Event('sesion-expirada'))
  }

  if (!respuesta.ok) {
    throw new Error(
      datos?.error || `Error HTTP ${respuesta.status}`
    )
  }

  return datos
}

export function listarClientes() {
  return solicitar()
}

export function obtenerCliente(id) {
  return solicitar(`/${id}`)
}

export function crearCliente(cliente) {
  return solicitar('', {
    method: 'POST',
    body: JSON.stringify(cliente),
  })
}

export function actualizarCliente(id, cliente) {
  return solicitar(`/${id}`, {
    method: 'PUT',
    body: JSON.stringify(cliente),
  })
}

export function desactivarCliente(id) {
  return solicitar(`/${id}`, {
    method: 'DELETE',
  })
}
