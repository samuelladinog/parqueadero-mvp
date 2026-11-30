import { useState } from 'react'
import { ErrorApi, fechaHora, mensajeDeError, salidas } from '../api/cliente'
import CamaraPlacas from '../componentes/CamaraPlacas'

const MODOS = [
  { id: 'real', titulo: 'Cámara real' },
  { id: 'camara', titulo: 'Cámara (simulador)' },
  { id: 'manual', titulo: 'Digitación manual' },
]

/** Barrera simulada: verde y abierta, o roja y cerrada, siempre con el motivo (F-05, RN-06). */
function Barrera({ decision }) {
  if (!decision) {
    return (
      <div className="barrera barrera-espera" aria-live="polite">
        <span className="barrera-brazo" />
        <p className="barrera-estado">Esperando vehículo</p>
        <p className="secundario">Lee una placa para decidir si la barrera abre.</p>
      </div>
    )
  }
  return (
    <div className={`barrera ${decision.abre ? 'barrera-abierta' : 'barrera-cerrada'}`} aria-live="polite">
      <span className="barrera-brazo" />
      <p className="barrera-estado">{decision.abre ? 'BARRERA ABIERTA' : 'BARRERA CERRADA'}</p>
      <p className="barrera-placa">{decision.placa}</p>
      <p className="barrera-motivo">{decision.motivo}</p>
    </div>
  )
}

/** Carril de salida (HU-09): la barrera abre solo si el cobro está pagado o no existe. */
export default function CarrilSalida() {
  const [modo, setModo] = useState('camara')
  const [placa, setPlaca] = useState('')
  const [confianza, setConfianza] = useState(95)
  const [enviando, setEnviando] = useState(false)
  const [error, setError] = useState('')
  const [dudosa, setDudosa] = useState(null)
  const [decision, setDecision] = useState(null)
  const [historial, setHistorial] = useState([])

  function limpiar() {
    setPlaca('')
    setError('')
    setDudosa(null)
  }

  async function ejecutar(operacion) {
    setEnviando(true)
    setError('')
    try {
      const resultado = await operacion()
      setDecision(resultado)
      setHistorial((anteriores) => [{ ...resultado, hora: new Date().toISOString() }, ...anteriores].slice(0, 8))
      limpiar()
    } catch (e) {
      if (e instanceof ErrorApi && e.estado === 409 && e.problema.requiereValidacion) {
        setDecision(null)
        setDudosa({
          placaLeida: e.problema.placaLeida,
          confianza: e.problema.confianza,
          placaConfirmada: e.problema.placaLeida,
        })
      } else {
        setError(mensajeDeError(e, 'registrar salidas'))
      }
    } finally {
      setEnviando(false)
    }
  }

  function leer(evento) {
    evento.preventDefault()
    if (modo === 'camara') ejecutar(() => salidas.desdeCamara(placa, confianza / 100))
    else ejecutar(() => salidas.manual(placa))
  }

  function leerConCamara({ placa: leida, confianza: lecturaConfianza }) {
    ejecutar(() => salidas.desdeCamara(leida, lecturaConfianza / 100))
  }

  function validar(evento) {
    evento.preventDefault()
    ejecutar(() => salidas.validada(dudosa.placaLeida, dudosa.placaConfirmada, dudosa.confianza))
  }

  return (
    <div className="columnas">
      <section className="tarjeta">
        <h2>Carril de salida</h2>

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
          <CamaraPlacas onLectura={leerConCamara} ocupado={enviando} accion="leer en la salida" />
        )}

        {!dudosa && modo !== 'real' && (
          <form className="formulario" onSubmit={leer}>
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
              </label>
            )}

            <button type="submit" className="boton-primario" disabled={enviando}>
              {enviando ? 'Consultando…' : 'Leer placa en la salida'}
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
              <button type="submit" className="boton-primario" disabled={enviando}>Validar y decidir</button>
              <button type="button" className="boton-secundario" onClick={limpiar}>Cancelar</button>
            </div>
          </form>
        )}

        {error && <p className="aviso aviso-error" role="alert">{error}</p>}
      </section>

      <section className="tarjeta">
        <h2>Barrera</h2>
        <Barrera decision={decision} />

        <h2 className="separado">Últimas decisiones</h2>
        {historial.length === 0
          ? <p className="secundario">Aún no hay salidas en esta sesión.</p>
          : (
            <table className="tabla">
              <thead><tr><th>Placa</th><th>Hora</th><th>Barrera</th><th>Motivo</th></tr></thead>
              <tbody>
                {historial.map((h) => (
                  <tr key={h.hora}>
                    <td><strong>{h.placa}</strong></td>
                    <td>{fechaHora(h.hora)}</td>
                    <td><span className={`etiqueta ${h.abre ? 'etiqueta-ok' : 'etiqueta-error'}`}>
                      {h.abre ? 'Abrió' : 'No abrió'}
                    </span></td>
                    <td>{h.motivo}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
      </section>
    </div>
  )
}
