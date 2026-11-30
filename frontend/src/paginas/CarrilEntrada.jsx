import { useState } from 'react'
import { ErrorApi, ingresos } from '../api/cliente'
import CamaraPlacas from '../componentes/CamaraPlacas'

const MODOS = [
  { id: 'real', titulo: 'Cámara real' },
  { id: 'camara', titulo: 'Cámara (simulador)' },
  { id: 'manual', titulo: 'Digitación manual' },
]

const formatoHora = new Intl.DateTimeFormat('es-CO', { dateStyle: 'short', timeStyle: 'medium' })

/** Carril de entrada (HU-01 y HU-03): registra el ingreso o pide validar una lectura dudosa. */
export default function CarrilEntrada() {
  const [modo, setModo] = useState('camara')
  const [placa, setPlaca] = useState('')
  const [confianza, setConfianza] = useState(95)
  const [enviando, setEnviando] = useState(false)
  const [error, setError] = useState('')
  const [dudosa, setDudosa] = useState(null)
  const [registros, setRegistros] = useState([])

  function limpiar() {
    setPlaca('')
    setError('')
    setDudosa(null)
  }

  async function ejecutar(operacion) {
    setEnviando(true)
    setError('')
    try {
      const evento = await operacion()
      setRegistros((anteriores) => [evento, ...anteriores].slice(0, 8))
      limpiar()
    } catch (e) {
      if (e instanceof ErrorApi && e.estado === 409 && e.problema.requiereValidacion) {
        setDudosa({
          placaLeida: e.problema.placaLeida,
          confianza: e.problema.confianza,
          placaConfirmada: e.problema.placaLeida,
        })
      } else if (e instanceof ErrorApi && e.estado === 403) {
        setError('Tu usuario no tiene permiso para registrar ingresos.')
      } else if (e instanceof ErrorApi) {
        setError(e.message)
      } else {
        setError('No se pudo conectar con el servidor.')
      }
    } finally {
      setEnviando(false)
    }
  }

  function registrar(evento) {
    evento.preventDefault()
    if (modo === 'camara') ejecutar(() => ingresos.desdeCamara(placa, confianza / 100))
    else ejecutar(() => ingresos.manual(placa))
  }

  function registrarLectura({ placa: leida, confianza: lecturaConfianza }) {
    ejecutar(() => ingresos.desdeCamara(leida, lecturaConfianza / 100))
  }

  function validar(evento) {
    evento.preventDefault()
    ejecutar(() => ingresos.validada(dudosa.placaLeida, dudosa.placaConfirmada, dudosa.confianza))
  }

  return (
    <div className="columnas">
      <section className="tarjeta">
        <h2>Carril de entrada</h2>

        <div className="pestanas" role="tablist">
          {MODOS.map((m) => (
            <button key={m.id} role="tab" aria-selected={modo === m.id}
                    className={modo === m.id ? 'activo' : ''}
                    onClick={() => { setModo(m.id); limpiar() }}>
              {m.titulo}
            </button>
          ))}
        </div>

        {!dudosa && modo === 'real' && (
          <CamaraPlacas onLectura={registrarLectura} ocupado={enviando} accion="registrar ingreso" />
        )}

        {!dudosa && modo !== 'real' && (
          <form className="formulario" onSubmit={registrar}>
            <label>
              Placa {modo === 'camara' ? 'leída por la cámara' : 'digitada'}
              <input value={placa} onChange={(e) => setPlaca(e.target.value)}
                     placeholder="ABC123 o ABC12D" required autoFocus />
            </label>

            {modo === 'camara' && (
              <label>
                Confianza de la lectura: <strong>{confianza}%</strong>
                <input type="range" min="0" max="100" value={confianza}
                       onChange={(e) => setConfianza(Number(e.target.value))} />
                <span className="secundario">Por debajo del umbral de la sede (85%) se pide validación.</span>
              </label>
            )}

            <button type="submit" className="boton-primario" disabled={enviando}>
              {enviando ? 'Registrando…' : 'Registrar ingreso'}
            </button>
          </form>
        )}

        {dudosa && (
          <form className="formulario validacion" onSubmit={validar}>
            <p className="aviso aviso-alerta">
              Lectura dudosa: la cámara leyó <strong>{dudosa.placaLeida}</strong> con{' '}
              {dudosa.confianza}% de confianza. Confirma o corrige la placa.
            </p>
            <label>
              Placa confirmada
              <input value={dudosa.placaConfirmada} required autoFocus
                     onChange={(e) => setDudosa({ ...dudosa, placaConfirmada: e.target.value })} />
            </label>
            <div className="acciones">
              <button type="submit" className="boton-primario" disabled={enviando}>
                {dudosa.placaConfirmada.replace(/[\s-]/g, '').toUpperCase() === dudosa.placaLeida
                  ? 'Confirmar placa' : 'Registrar corrección'}
              </button>
              <button type="button" className="boton-secundario" onClick={limpiar}>Cancelar</button>
            </div>
          </form>
        )}

        {error && <p className="aviso aviso-error" role="alert">{error}</p>}
      </section>

      <section className="tarjeta">
        <h2>Últimos ingresos</h2>
        {registros.length === 0
          ? <p className="secundario">Aún no hay ingresos en esta sesión.</p>
          : (
            <table className="tabla">
              <thead>
                <tr><th>Placa</th><th>Tipo</th><th>Hora</th><th>Lectura</th></tr>
              </thead>
              <tbody>
                {registros.map((r) => (
                  <tr key={r.id}>
                    <td><strong>{r.placa}</strong></td>
                    <td>{r.tipoVehiculo}</td>
                    <td>{formatoHora.format(new Date(r.fechaHora))}</td>
                    <td title={r.observacion ?? ''}>
                      {r.lecturaManual ? 'Manual' : `Automática (${r.confianza}%)`}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
      </section>
    </div>
  )
}
