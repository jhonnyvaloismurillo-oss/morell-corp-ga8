// Valida los datos del proveedor según las restricciones
// establecidas en la entidad Java del backend Morell Corp.
export function validarProveedor(proveedor) {
  const errores = {}

  if (!proveedor.nit?.trim()) {
    errores.nit = 'El NIT es obligatorio.'
  } else if (proveedor.nit.length > 20) {
    errores.nit = 'Máximo 20 caracteres.'
  }

  if (!proveedor.razonSocial?.trim()) {
    errores.razonSocial = 'La razón social es obligatoria.'
  } else if (proveedor.razonSocial.length > 120) {
    errores.razonSocial = 'Máximo 120 caracteres.'
  }

  if ((proveedor.contacto || '').length > 100) {
    errores.contacto = 'Máximo 100 caracteres.'
  }

  const telefono = proveedor.telefono || ''

  if (telefono.length > 20) {
    errores.telefono = 'Máximo 20 caracteres.'
  } else if (
    telefono &&
    !/^[+]?[0-9 ()-]*[0-9][0-9 ()-]*$/.test(telefono)
  ) {
    errores.telefono = 'Teléfono inválido.'
  }

  const correo = proveedor.correo || ''

  if (correo.length > 120) {
    errores.correo = 'Máximo 120 caracteres.'
  } else if (
    correo &&
    !/^[^\s@]+@[^\s@]+$/.test(correo)
  ) {
    errores.correo = 'Correo electrónico inválido.'
  }

  if ((proveedor.direccion || '').length > 180) {
    errores.direccion = 'Máximo 180 caracteres.'
  }

  if (typeof proveedor.estado !== 'boolean') {
    errores.estado = 'Debe seleccionar un estado válido.'
  }

  return errores
}
