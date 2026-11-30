import { useEffect, useState } from 'react'
import { cerrarSesion, perfilActual } from './api/cliente'
import InicioSesion from './paginas/InicioSesion'
import CarrilEntrada from './paginas/CarrilEntrada'
import CarrilSalida from './paginas/CarrilSalida'
import Caja from './paginas/Caja'
import Tarifas from './paginas/Tarifas'
import Consultas from './paginas/Consultas'

// Secciones del sistema y los roles que pueden verlas (HU-06).
const SECCIONES = [
  { id: 'entrada', titulo: 'Carril de entrada', roles: ['OPERADOR', 'ADMIN'] },
  { id: 'salida', titulo: 'Carril de salida', roles: ['OPERADOR', 'ADMIN'] },
  { id: 'caja', titulo: 'Caja', roles: ['OPERADOR', 'ADMIN'] },
  { id: 'tarifas', titulo: 'Tarifas', roles: ['ADMIN'] },
  { id: 'consultas', titulo: 'Consultas', roles: ['ADMIN'] },
]

export default function App() {
  const [perfil, setPerfil] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [seccion, setSeccion] = useState('entrada')

  const [sinConexion, setSinConexion] = useState(false)

  function cargarPerfil() {
    setCargando(true)
    setSinConexion(false)
    perfilActual()
      .then(setPerfil)
      .catch(() => setSinConexion(true))
      .finally(() => setCargando(false))
  }

  useEffect(cargarPerfil, [])

  if (cargando) return <main className="centrado"><p className="secundario">Cargando…</p></main>
  if (sinConexion) {
    return (
      <main className="centrado">
        <div className="tarjeta formulario-sesion">
          <p className="aviso aviso-error" role="alert">No se pudo conectar con el servidor. Tu sesión se conserva.</p>
          <button className="boton-primario" onClick={cargarPerfil}>Reintentar</button>
        </div>
      </main>
    )
  }
  if (!perfil) return <InicioSesion alIniciar={setPerfil} />

  const visibles = SECCIONES.filter((s) => s.roles.includes(perfil.rol))
  const actual = visibles.find((s) => s.id === seccion) ?? visibles[0]

  function salir() {
    cerrarSesion()
    setPerfil(null)
  }

  return (
    <div className="aplicacion">
      <header className="barra">
        <strong className="marca">Parqueadero MVP</strong>
        <nav className="menu">
          {visibles.map((s) => (
            <button key={s.id} className={s.id === actual.id ? 'activo' : ''} onClick={() => setSeccion(s.id)}>
              {s.titulo}
            </button>
          ))}
        </nav>
        <div className="usuario">
          <span>{perfil.nombre} · <em>{perfil.rol}</em></span>
          <button className="boton-enlace" onClick={salir}>Salir</button>
        </div>
      </header>

      <main className="contenido">
        {actual.id === 'entrada' && <CarrilEntrada />}
        {actual.id === 'salida' && <CarrilSalida />}
        {actual.id === 'caja' && <Caja />}
        {actual.id === 'tarifas' && <Tarifas />}
        {actual.id === 'consultas' && <Consultas />}
      </main>
    </div>
  )
}
