import { useEffect, useRef, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'

import ProveedorSearch from '../components/ProveedorSearch'
import ProveedorTable from '../components/ProveedorTable'
import ProveedorDetail from '../components/ProveedorDetail'
import ProveedorForm from '../components/ProveedorForm'
import ConfirmDeleteModal from '../components/ConfirmDeleteModal'
import FeedbackMessage from '../components/FeedbackMessage'
import LoadingIndicator from '../components/LoadingIndicator'

import {
  listarProveedores,
  obtenerProveedor,
  crearProveedor,
  actualizarProveedor,
  eliminarProveedor,
} from '../services/proveedorService'

// Coordina las operaciones y el estado del módulo.
export default function ProveedoresPage({ mode = 'listar', administrador = false }) {
  const navigate = useNavigate()
  const { id } = useParams()

  const [proveedores, setProveedores] = useState([])
  const [filtro, setFiltro] = useState('')
  const [seleccion, setSeleccion] = useState(null)
  const [pendienteEliminar, setPendienteEliminar] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [ocupado, setOcupado] = useState(false)
  const [mensaje, setMensaje] = useState(null)
  const [errores, setErrores] = useState({})
  const [revision, setRevision] = useState(0)

  const bloqueo = useRef(false)

  // Consulta los datos correspondientes a la ruta activa.
  useEffect(() => {
    let vigente = true

    async function cargarDatos() {
      setCargando(true)
      setSeleccion(null)
      setErrores({})

      try {
        if (mode === 'listar') {
          const datos = await listarProveedores()
          if (vigente) setProveedores(datos)
        } else if (mode === 'detalle' || mode === 'editar') {
          const datos = await obtenerProveedor(id)
          if (vigente) setSeleccion(datos)
        }
      } catch (error) {
        if (vigente) {
          setMensaje({
            type: 'error',
            message: error.message,
          })
        }
      } finally {
        if (vigente) setCargando(false)
      }
    }

    cargarDatos()

    return () => {
      vigente = false
    }
  }, [mode, id, revision])

  function volver() {
    setErrores({})
    navigate('/proveedores')
  }

  // Registra o actualiza sin enviar el identificador.
  async function guardarProveedor(datos) {
    if (!administrador || bloqueo.current) return

    bloqueo.current = true
    setOcupado(true)
    setErrores({})

    try {
      if (mode === 'editar') {
        await actualizarProveedor(id, datos)
      } else {
        await crearProveedor(datos)
      }

      setMensaje({
        type: 'success',
        message: mode === 'editar'
          ? 'Proveedor actualizado correctamente.'
          : 'Proveedor registrado correctamente.',
      })

      volver()
    } catch (error) {
      const campos = error.datos?.campos || error.datos?.errores || error.datos?.errors

      if (error.status === 400 && campos &&
          typeof campos === 'object' && !Array.isArray(campos)) {
        setErrores(campos)
      }

      setMensaje({
        type: 'error',
        message: error.message,
      })
    } finally {
      bloqueo.current = false
      setOcupado(false)
    }
  }

  // Elimina únicamente después de la confirmación explícita.
  async function confirmarEliminacion() {
    if (!administrador || !pendienteEliminar || bloqueo.current) return

    bloqueo.current = true
    setOcupado(true)

    try {
      await eliminarProveedor(pendienteEliminar.idProveedor)

      setPendienteEliminar(null)
      setMensaje({
        type: 'success',
        message: 'Proveedor eliminado correctamente.',
      })

      setRevision((anterior) => anterior + 1)
    } catch (error) {
      setPendienteEliminar(null)
      setMensaje({
        type: 'error',
        message: error.message,
      })
      setRevision((anterior) => anterior + 1)
    } finally {
      bloqueo.current = false
      setOcupado(false)
    }
  }

  // Filtrado local por NIT o razón social.
  const texto = filtro.trim().toLowerCase()

  const resultados = proveedores.filter((proveedor) =>
    proveedor.nit.toLowerCase().includes(texto) ||
    proveedor.razonSocial.toLowerCase().includes(texto)
  )

  return (
    <>
      <header className="page-header">
        <div>
          <p className="eyebrow">Gestión administrativa</p>
          <h1>Gestión de proveedores</h1>
          <p>Consulta y administra los proveedores de Morell Corp.</p>
        </div>

        {administrador && mode === 'listar' && (
          <button
            className="primary"
            disabled={cargando || ocupado}
            onClick={() => navigate('/proveedores/nuevo')}
          >
            + Nuevo proveedor
          </button>
        )}
      </header>

      <FeedbackMessage
        type={mensaje?.type}
        message={mensaje?.message}
        onDismiss={() => setMensaje(null)}
      />

      <LoadingIndicator active={cargando} />

      {!cargando && mode === 'listar' && (
        <section className="card">
          <div className="toolbar">
            <ProveedorSearch
              value={filtro}
              onChange={setFiltro}
            />

            <button
              disabled={ocupado}
              onClick={() => setRevision((valor) => valor + 1)}
            >
              Actualizar listado
            </button>
          </div>

          <p className="record-count">
            {resultados.length} de {proveedores.length} proveedores
          </p>

          <ProveedorTable
            proveedores={resultados}
            administrador={administrador}
            onView={(idProveedor) =>
              navigate(`/proveedores/${idProveedor}`)}
            onEdit={(idProveedor) =>
              navigate(`/proveedores/${idProveedor}/editar`)}
            onDelete={setPendienteEliminar}
          />
        </section>
      )}

      {!cargando && mode === 'detalle' && seleccion && (
        <ProveedorDetail
          proveedor={seleccion}
          onClose={volver}
        />
      )}

      {administrador && !cargando && (
        mode === 'nuevo' || (mode === 'editar' && seleccion)
      ) && (
        <ProveedorForm
          key={`${mode}-${id || 'nuevo'}`}
          initialValues={seleccion || {}}
          mode={mode}
          onSubmit={guardarProveedor}
          onCancel={volver}
          errors={errores}
          busy={ocupado}
        />
      )}

      {!cargando && !seleccion &&
        (mode === 'detalle' || mode === 'editar') && (
          <div className="form-actions">
            <button onClick={() => setRevision((valor) => valor + 1)}>
              Reintentar
            </button>
            <button onClick={volver}>
              Volver al listado
            </button>
          </div>
        )}

      {administrador && pendienteEliminar && (
        <ConfirmDeleteModal
          proveedor={pendienteEliminar}
          onConfirm={confirmarEliminacion}
          onCancel={() => setPendienteEliminar(null)}
          busy={ocupado}
        />
      )}
    </>
  )
}
