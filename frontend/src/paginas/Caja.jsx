import { useState } from 'react'
import { caja, fechaHora, mensajeDeError, pesos } from '../api/cliente'

const ESTADOS = {
  PENDIENTE: { texto: 'Pendiente de pago', clase: 'etiqueta-alerta' },
  PAGADO: { texto: 'Pagado', clase: 'etiqueta-ok' },
  VENCIDO: { texto: 'Pase vencido', clase: 'etiqueta-error' },
  ANULADO: { texto: 'Anulado', clase: 'etiqueta-neutra' },
}

/** Clave nueva por cada intento de pago: si la red repite la petición, el backend no cobra dos veces. */
const nuevaClave = () => `caja-${crypto.randomUUID()}`

/** Caja del operador (HU-08): busca el cobro del día de una placa y registra el pago en efectivo. */
export default function Caja() {
  const [placa, setPlaca] = useState('')
  const [buscando, setBuscando] = useState(false)
  const [pagando, setPagando] = useState(false)
  const [cobro, setCobro] = useState(undefined)
  const [pago, setPago] = useState(null)
  const [clave, setClave] = useState(nuevaClave)
  const [error, setError] = useState('')

  async function buscar(evento) {
    evento.preventDefault()
    setBuscando(true)
    setError('')
    setPago(null)
    try {
      setCobro(await caja.cobroPorAtender(placa.trim()))
      setClave(nuevaClave())
    } catch (e) {
      setCobro(undefined)
      setError(mensajeDeError(e, 'consultar cobros'))
    } finally {
      setBuscando(false)
    }
  }

  async function pagar() {
    setPagando(true)
    setError('')
    try {
      const resultado = await caja.pagarEnEfectivo(cobro.id, clave)
      setPago(resultado)
      setCobro({ ...cobro, estado: 'PAGADO', permiteSalida: true })
    } catch (e) {
      setError(mensajeDeError(e, 'registrar pagos'))
    } finally {
      setPagando(false)
    }
  }

  const estado = cobro ? ESTADOS[cobro.estado] ?? { texto: cobro.estado, clase: 'etiqueta-neutra' } : null

  return (
    <div className="columnas">
      <section className="tarjeta">
        <h2>Caja</h2>
        <p className="secundario">
          Busca la placa para ver lo que debe: una deuda de días anteriores o el cobro del día operativo (06:00 a 05:59).
        </p>
        <form className="formulario" onSubmit={buscar}>
          <label>
            Placa
            <input value={placa} onChange={(e) => setPlaca(e.target.value)}
                   placeholder="ABC123" required autoFocus />
          </label>
          <button type="submit" className="boton-primario" disabled={buscando}>
            {buscando ? 'Buscando…' : 'Buscar cobro'}
          </button>
        </form>
        {error && <p className="aviso aviso-error separado" role="alert">{error}</p>}
      </section>

      <section className="tarjeta">
        <h2>Cobro por atender</h2>
        {cobro === undefined && <p className="secundario">Busca una placa para ver su cobro.</p>}
        {cobro === null && (
          <p className="aviso aviso-ok">
            La placa no tiene deudas pendientes ni cobro hoy (por ejemplo, una moto con tarifa $0). Puede salir sin pagar.
          </p>
        )}
        {cobro && (
          <div className="detalle">
            <p className="importe">{pesos(cobro.valor)}</p>
            <p><span className={`etiqueta ${estado.clase}`}>{estado.texto}</span></p>
            <dl className="datos">
              <dt>Placa</dt><dd>{cobro.placa}</dd>
              <dt>Día operativo</dt><dd>{cobro.diaOperativo}</dd>
              <dt>Generado</dt><dd>{fechaHora(cobro.fechaCreacion)}</dd>
            </dl>

            {cobro.estado === 'PENDIENTE' && (
              <p className="aviso aviso-alerta">Mientras este cobro esté pendiente, la barrera de salida no abre.</p>
            )}
            {cobro.estado === 'PENDIENTE' && (
              <button className="boton-primario" onClick={pagar} disabled={pagando}>
                {pagando ? 'Registrando pago…' : `Registrar pago en efectivo de ${pesos(cobro.valor)}`}
              </button>
            )}

            {pago && (
              <div className="aviso aviso-ok" role="status">
                <strong>{pago.mensaje}.</strong> Pase válido hasta {fechaHora(pago.paseValidoHasta)}: puede salir y
                volver a entrar hoy sin un cobro nuevo.
              </div>
            )}
          </div>
        )}
      </section>
    </div>
  )
}
