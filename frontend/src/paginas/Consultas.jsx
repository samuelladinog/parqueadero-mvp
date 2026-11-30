import { useEffect, useState } from 'react'
import { consultas, fechaHora, mensajeDeError, pesos } from '../api/cliente'

const VISTAS = [
  { id: 'eventos', titulo: 'Ingresos y salidas' },
  { id: 'cobros', titulo: 'Cobros' },
]

const ETIQUETA_COBRO = {
  PENDIENTE: 'etiqueta-alerta',
  PAGADO: 'etiqueta-ok',
  VENCIDO: 'etiqueta-error',
  ANULADO: 'etiqueta-neutra',
}

function TablaEventos({ registros }) {
  return (
    <table className="tabla">
      <thead>
        <tr><th>Fecha y hora</th><th>Placa</th><th>Tipo</th><th>Vehículo</th><th>Lectura</th><th>Observación</th></tr>
      </thead>
      <tbody>
        {registros.map((e) => (
          <tr key={e.id}>
            <td>{fechaHora(e.fechaHora)}</td>
            <td><strong>{e.placa}</strong></td>
            <td><span className={`etiqueta ${e.tipo === 'INGRESO' ? 'etiqueta-neutra' : 'etiqueta-ok'}`}>{e.tipo}</span></td>
            <td>{e.tipoVehiculo}</td>
            <td>{e.lecturaManual ? 'Manual' : `Automática (${Number(e.confianza)}%)`}</td>
            <td>{e.observacion ?? ''}</td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}

function TablaCobros({ registros }) {
  return (
    <table className="tabla">
      <thead><tr><th>Día operativo</th><th>Placa</th><th>Valor</th><th>Estado</th><th>Generado</th></tr></thead>
      <tbody>
        {registros.map((c) => (
          <tr key={c.id}>
            <td>{c.diaOperativo}</td>
            <td><strong>{c.placa}</strong></td>
            <td>{pesos(c.valor)}</td>
            <td><span className={`etiqueta ${ETIQUETA_COBRO[c.estado] ?? 'etiqueta-neutra'}`}>{c.estado}</span></td>
            <td>{fechaHora(c.fechaCreacion)}</td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}

/** Consultas del administrador (HU-10): eventos y cobros filtrados por placa, fecha y estado. */
export default function Consultas() {
  const [vista, setVista] = useState('eventos')
  const [placa, setPlaca] = useState('')
  const [fecha, setFecha] = useState('')
  const [estado, setEstado] = useState('')
  const [resultado, setResultado] = useState(null)
  const [cargando, setCargando] = useState(false)
  const [error, setError] = useState('')

  async function consultar(vistaElegida = vista) {
    setCargando(true)
    setError('')
    try {
      setResultado(vistaElegida === 'eventos'
        ? await consultas.eventos(placa.trim(), fecha)
        : await consultas.cobros(placa.trim(), fecha, estado))
    } catch (e) {
      setResultado(null)
      setError(mensajeDeError(e, 'hacer consultas'))
    } finally {
      setCargando(false)
    }
  }

  useEffect(() => { consultar('eventos') }, []) // eslint-disable-line react-hooks/exhaustive-deps

  function cambiarVista(id) {
    setVista(id)
    setResultado(null)
    consultar(id)
  }

  return (
    <section className="tarjeta">
      <h2>Consultas</h2>
      <div className="pestanas" role="tablist">
        {VISTAS.map((v) => (
          <button key={v.id} role="tab" aria-selected={vista === v.id}
                  className={vista === v.id ? 'activo' : ''} onClick={() => cambiarVista(v.id)}>
            {v.titulo}
          </button>
        ))}
      </div>

      <form className="filtros" onSubmit={(e) => { e.preventDefault(); consultar() }}>
        <label>
          Placa
          <input value={placa} onChange={(e) => setPlaca(e.target.value)} placeholder="Todas" />
        </label>
        <label>
          {vista === 'eventos' ? 'Fecha' : 'Día operativo'}
          <input type="date" value={fecha} onChange={(e) => setFecha(e.target.value)} />
        </label>
        {vista === 'cobros' && (
          <label>
            Estado
            <select value={estado} onChange={(e) => setEstado(e.target.value)}>
              <option value="">Todos</option>
              <option value="PENDIENTE">Pendiente</option>
              <option value="PAGADO">Pagado</option>
            </select>
          </label>
        )}
        <button type="submit" className="boton-primario" disabled={cargando}>
          {cargando ? 'Consultando…' : 'Consultar'}
        </button>
      </form>
      <p className="secundario">
        {vista === 'eventos'
          ? 'Los eventos se filtran por día calendario.'
          : 'Los cobros se filtran por día operativo (de 06:00 a 05:59 del día siguiente).'}
      </p>

      {error && <p className="aviso aviso-error" role="alert">{error}</p>}
      {resultado && resultado.total === 0 && <p className="aviso aviso-alerta">{resultado.mensaje}</p>}
      {resultado && resultado.total > 0 && (
        <>
          <p className="secundario">{resultado.total} registro(s)</p>
          <div className="desplazable">
            {vista === 'eventos'
              ? <TablaEventos registros={resultado.registros} />
              : <TablaCobros registros={resultado.registros} />}
          </div>
        </>
      )}
    </section>
  )
}
