import { useEffect, useState } from 'react'
import { mensajeDeError, pesos, tarifas } from '../api/cliente'

const COMBINACIONES = [
  { tipo: 'CARRO', franja: 'DIURNA', nombre: 'Carro diurna', inicio: '06:00', fin: '18:00' },
  { tipo: 'CARRO', franja: 'NOCTURNA', nombre: 'Carro nocturna', inicio: '18:00', fin: '06:00' },
  { tipo: 'MOTO', franja: 'DIURNA', nombre: 'Moto diurna', inicio: '06:00', fin: '18:00' },
  { tipo: 'MOTO', franja: 'NOCTURNA', nombre: 'Moto nocturna', inicio: '18:00', fin: '06:00' },
]

const hora = (valor) => (valor ?? '').slice(0, 5)
const clave = (tipo, franja) => `${tipo}-${franja}`

/** Tarifas de la sede (HU-05): el administrador ve y ajusta el valor y el horario de cada franja. */
export default function Tarifas() {
  const [actuales, setActuales] = useState({})
  const [edicion, setEdicion] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [guardando, setGuardando] = useState(false)
  const [error, setError] = useState('')
  const [aviso, setAviso] = useState('')

  async function cargar() {
    setCargando(true)
    try {
      const lista = await tarifas.listar()
      setActuales(Object.fromEntries(lista.filter((t) => t.activa)
        .map((t) => [clave(t.tipoVehiculo, t.franja), t])))
      setError('')
    } catch (e) {
      setError(mensajeDeError(e, 'ver las tarifas'))
    } finally {
      setCargando(false)
    }
  }

  useEffect(() => { cargar() }, [])

  function editar(c) {
    const t = actuales[clave(c.tipo, c.franja)]
    setAviso('')
    setError('')
    setEdicion({
      ...c,
      nombre: t?.nombre ?? c.nombre,
      inicio: hora(t?.horaInicio) || c.inicio,
      fin: hora(t?.horaFin) || c.fin,
      valor: t ? String(t.valor) : '',
    })
  }

  async function guardar(evento) {
    evento.preventDefault()
    setGuardando(true)
    setError('')
    try {
      await tarifas.configurar(edicion.tipo, edicion.franja, {
        nombre: edicion.nombre,
        horaInicio: edicion.inicio,
        horaFin: edicion.fin,
        valor: Number(edicion.valor),
      })
      setAviso(`Tarifa "${edicion.nombre}" guardada. Aplica a los cobros que se generen desde ahora.`)
      setEdicion(null)
      await cargar()
    } catch (e) {
      setError(mensajeDeError(e, 'modificar tarifas'))
    } finally {
      setGuardando(false)
    }
  }

  return (
    <div className="columnas">
      <section className="tarjeta">
        <h2>Tarifas de la sede</h2>
        <p className="secundario">
          La tarifa se toma de la franja del primer ingreso del día operativo. La nocturna debe ser menor que la
          diurna y las franjas de un mismo tipo no se pueden cruzar.
        </p>
        {cargando
          ? <p className="secundario">Cargando…</p>
          : (
            <table className="tabla">
              <thead><tr><th>Tarifa</th><th>Horario</th><th>Valor</th><th /></tr></thead>
              <tbody>
                {COMBINACIONES.map((c) => {
                  const t = actuales[clave(c.tipo, c.franja)]
                  return (
                    <tr key={clave(c.tipo, c.franja)}>
                      <td><strong>{t?.nombre ?? c.nombre}</strong></td>
                      <td>{t ? `${hora(t.horaInicio)} a ${hora(t.horaFin)}` : <em>Sin configurar</em>}</td>
                      <td>{t ? pesos(t.valor) : '—'}</td>
                      <td><button className="boton-enlace" onClick={() => editar(c)}>Editar</button></td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          )}
        {aviso && <p className="aviso aviso-ok separado" role="status">{aviso}</p>}
      </section>

      <section className="tarjeta">
        <h2>{edicion ? `Editar: ${edicion.tipo.toLowerCase()} ${edicion.franja.toLowerCase()}` : 'Editar tarifa'}</h2>
        {!edicion && <p className="secundario">Elige una tarifa de la lista para cambiarla.</p>}
        {edicion && (
          <form className="formulario" onSubmit={guardar}>
            <label>
              Nombre
              <input value={edicion.nombre} maxLength={100} required
                     onChange={(e) => setEdicion({ ...edicion, nombre: e.target.value })} />
            </label>
            <div className="fila">
              <label>
                Desde
                <input type="time" value={edicion.inicio} required
                       onChange={(e) => setEdicion({ ...edicion, inicio: e.target.value })} />
              </label>
              <label>
                Hasta
                <input type="time" value={edicion.fin} required
                       onChange={(e) => setEdicion({ ...edicion, fin: e.target.value })} />
              </label>
            </div>
            <label>
              Valor en pesos
              <input type="number" min="0" step="100" value={edicion.valor} required
                     onChange={(e) => setEdicion({ ...edicion, valor: e.target.value })} />
            </label>
            <div className="acciones">
              <button type="submit" className="boton-primario" disabled={guardando}>
                {guardando ? 'Guardando…' : 'Guardar tarifa'}
              </button>
              <button type="button" className="boton-secundario" onClick={() => setEdicion(null)}>Cancelar</button>
            </div>
          </form>
        )}
        {error && <p className="aviso aviso-error separado" role="alert">{error}</p>}
      </section>
    </div>
  )
}
