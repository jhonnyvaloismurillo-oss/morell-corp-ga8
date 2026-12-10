import { obtenerCsrf } from './authService.js'

// Servicio independiente de comunicación con la API REST.
const API_URL = '/api/proveedores'

// Conserva el código HTTP y los detalles del error.
async function solicitar(ruta = '', opciones = {}) {
  const metodo = (opciones.method || 'GET').toUpperCase()
  const headersSeguridad = {}

  if (!['GET', 'HEAD', 'OPTIONS'].includes(metodo)) {
    const csrf = await obtenerCsrf()
    headersSeguridad[csrf.headerName] = csrf.token
  }

  let respuesta

  try {
    respuesta = await fetch(`${API_URL}${ruta}`, {
      ...opciones,
      credentials: 'same-origin',
      headers: {
        'Content-Type': 'application/json',
        ...opciones.headers,
        ...headersSeguridad,
      },
    })
  } catch {
    throw new Error(
      'No fue posible conectar con el servidor. Verifica el backend e inténtalo nuevamente.'
    )
  }

  if (respuesta.status === 204) {
    return null
  }

  const datos = await respuesta.json().catch(() => null)

  if (!respuesta.ok) {
    if (respuesta.status === 401) {
      window.dispatchEvent(new Event('sesion-expirada'))
    }

    const mensajes = {
      400: 'Verifica los datos ingresados.',
      404: 'El proveedor solicitado no existe.',
      409: 'Existe un conflicto con los datos del proveedor.',
    }

    const error = new Error(
      datos?.mensaje ||
      datos?.message ||
      datos?.error ||
      mensajes[respuesta.status] ||
      `Error del servidor: ${respuesta.status}`
    )

    error.status = respuesta.status
    error.datos = datos

    throw error
  }

  if (datos === null) {
    throw new Error('Respuesta inválida del servidor.')
  }

  return datos
}

// Consulta el listado completo.
export function listarProveedores() {
  return solicitar()
}

// Consulta un proveedor por identificador.
export function obtenerProveedor(idProveedor) {
  return solicitar(`/${idProveedor}`)
}

// Registra un proveedor.
export function crearProveedor(proveedor) {
  return solicitar('', {
    method: 'POST',
    body: JSON.stringify(proveedor),
  })
}

// Actualiza un proveedor.
export function actualizarProveedor(idProveedor, proveedor) {
  return solicitar(`/${idProveedor}`, {
    method: 'PUT',
    body: JSON.stringify(proveedor),
  })
}

// Elimina un proveedor.
export function eliminarProveedor(idProveedor) {
  return solicitar(`/${idProveedor}`, {
    method: 'DELETE',
  })
}
