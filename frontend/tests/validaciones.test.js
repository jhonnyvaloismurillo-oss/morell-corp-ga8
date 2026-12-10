import { test } from 'node:test'
import assert from 'node:assert/strict'
import { validarProveedor } from '../src/utils/validaciones.js'

const proveedor = {
  nit: 'GA8-TEST-001',
  razonSocial: 'Proveedor de prueba',
  contacto: 'Contacto de prueba',
  telefono: '3000000000',
  correo: 'ga8@example.com',
  direccion: 'Direccion de prueba',
  estado: true
}

test('PU-F01: Aceptar proveedor valido', () => {
  assert.deepEqual(validarProveedor(proveedor), {})
})

test('PU-F02: Rechazar NIT vacio', () => {
  assert.ok(validarProveedor({...proveedor, nit: ''}).nit)
})

test('PU-F03: Rechazar razon social vacia', () => {
  assert.ok(validarProveedor({...proveedor, razonSocial: ''}).razonSocial)
})

test('PU-F04: Rechazar correo invalido', () => {
  assert.ok(validarProveedor({...proveedor, correo: 'incorrecto'}).correo)
})

test('PU-F05: Rechazar telefono invalido', () => {
  assert.ok(validarProveedor({...proveedor, telefono: 'abc'}).telefono)
})

test('PU-F06: Rechazar NIT demasiado largo', () => {
  assert.ok(validarProveedor({...proveedor, nit: 'A'.repeat(21)}).nit)
})

test('PU-F07: Rechazar estado invalido', () => {
  assert.ok(validarProveedor({...proveedor, estado: null}).estado)
})

test('PU-F08: Aceptar proveedor inactivo', () => {
  assert.deepEqual(validarProveedor({...proveedor, estado: false}), {})
})

test('PU-F09: Aceptar campos opcionales vacios', () => {
  assert.deepEqual(validarProveedor({
    ...proveedor,
    contacto: '',
    telefono: '',
    correo: '',
    direccion: ''
  }), {})
})
