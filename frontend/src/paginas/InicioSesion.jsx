import { useState } from 'react'
import { ErrorApi, iniciarSesion } from '../api/cliente'

export default function InicioSesion({ alIniciar }) {
  const [correo, setCorreo] = useState('')
  const [contrasena, setContrasena] = useState('')
  const [error, setError] = useState('')
  const [enviando, setEnviando] = useState(false)

  async function enviar(evento) {
    evento.preventDefault()
    setError('')
    setEnviando(true)
    try {
      const perfil = await iniciarSesion(correo.trim(), contrasena)
      alIniciar(perfil)
    } catch (e) {
      setError(e instanceof ErrorApi && e.estado === 401
        ? 'Correo o contraseña incorrectos'
        : 'No se pudo conectar con el servidor')
    } finally {
      setEnviando(false)
    }
  }

  return (
    <main className="centrado">
      <form className="tarjeta formulario-sesion" onSubmit={enviar}>
        <h1>Parqueadero MVP</h1>
        <p className="secundario">Inicia sesión con tu usuario de operador o administrador.</p>

        <label>
          Correo
          <input type="email" value={correo} onChange={(e) => setCorreo(e.target.value)}
                 autoComplete="username" required autoFocus />
        </label>
        <label>
          Contraseña
          <input type="password" value={contrasena} onChange={(e) => setContrasena(e.target.value)}
                 autoComplete="current-password" required />
        </label>

        {error && <p className="aviso aviso-error" role="alert">{error}</p>}

        <button type="submit" className="boton-primario" disabled={enviando}>
          {enviando ? 'Ingresando…' : 'Ingresar'}
        </button>
      </form>
    </main>
  )
}
