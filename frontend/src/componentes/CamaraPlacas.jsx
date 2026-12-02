import { useEffect, useRef, useState } from 'react'
import { leerPlaca } from '../ocr/reconocedor'

/**
 * Cámara real del carril (HU-11): toma la imagen de la cámara web o de una foto, lee la placa con OCR
 * y entrega la placa y la confianza al carril, que las envía al backend igual que el simulador.
 *
 * @param {{ onLectura: (lectura: {placa: string, confianza: number}) => void, ocupado: boolean, accion: string }} props
 */
export default function CamaraPlacas({ onLectura, ocupado, accion }) {
  const video = useRef(null)
  const flujo = useRef(null)
  const [encendida, setEncendida] = useState(false)
  const [leyendo, setLeyendo] = useState(false)
  const [resultado, setResultado] = useState(null)
  const [error, setError] = useState('')

  function apagar() {
    flujo.current?.getTracks().forEach((t) => t.stop())
    flujo.current = null
    setEncendida(false)
  }

  useEffect(() => apagar, [])

  async function encender() {
    setError('')
    try {
      flujo.current = await navigator.mediaDevices.getUserMedia({
        video: { facingMode: 'environment', width: { ideal: 1280 }, height: { ideal: 720 } },
        audio: false,
      })
      video.current.srcObject = flujo.current
      await video.current.play()
      setEncendida(true)
    } catch {
      setError('No se pudo abrir la cámara. Revisa que el navegador tenga permiso o sube una foto.')
    }
  }

  async function procesar(fuente, ancho, alto) {
    setLeyendo(true)
    setError('')
    setResultado(null)
    try {
      const lectura = await leerPlaca(fuente, ancho, alto)
      setResultado(lectura)
      if (lectura.placa) onLectura({ placa: lectura.placa, confianza: lectura.confianza })
    } catch {
      setError('No se pudo leer la imagen. Intenta de nuevo o usa la digitación manual.')
    } finally {
      setLeyendo(false)
    }
  }

  function capturar() {
    const v = video.current
    procesar(v, v.videoWidth, v.videoHeight)
  }

  function subirFoto(evento) {
    const archivo = evento.target.files?.[0]
    evento.target.value = ''
    if (!archivo) return
    const url = URL.createObjectURL(archivo)
    const imagen = new Image()
    imagen.onload = () => {
      procesar(imagen, imagen.naturalWidth, imagen.naturalHeight).finally(() => URL.revokeObjectURL(url))
    }
    imagen.onerror = () => {
      URL.revokeObjectURL(url)
      setError('El archivo no es una imagen válida.')
    }
    imagen.src = url
  }

  const trabajando = leyendo || ocupado

  return (
    <div className="camara">
      <div className={`camara-visor ${encendida ? '' : 'camara-apagada'}`}>
        <video ref={video} muted playsInline />
        {!encendida && <p className="secundario">Cámara apagada. Enciéndela o sube una foto de la placa.</p>}
        {encendida && <span className="camara-guia" aria-hidden="true" />}
      </div>

      <div className="acciones">
        {!encendida
          ? <button type="button" className="boton-secundario" onClick={encender} disabled={trabajando}>Encender cámara</button>
          : <button type="button" className="boton-secundario" onClick={apagar} disabled={trabajando}>Apagar cámara</button>}
        <label className="boton-secundario boton-archivo">
          Subir foto
          <input type="file" accept="image/*" capture="environment" onChange={subirFoto} disabled={trabajando} hidden />
        </label>
      </div>

      {encendida && (
        <button type="button" className="boton-primario" onClick={capturar} disabled={trabajando}>
          {leyendo ? 'Leyendo placa…' : ocupado ? 'Registrando…' : `Capturar y ${accion}`}
        </button>
      )}
      {!encendida && leyendo && <p className="secundario">Leyendo placa…</p>}

      <p className="secundario">
        Encuadra la placa dentro del recuadro. Si la confianza queda por debajo del umbral de la sede, el sistema pide confirmarla.
      </p>

      {resultado && (
        <div className="camara-resultado">
          <img src={resultado.imagen} alt="Imagen procesada para el OCR" />
          {resultado.placa
            ? <p>Placa detectada: <strong>{resultado.placa}</strong> ({resultado.tipo.toLowerCase()}), confianza {resultado.confianza}%</p>
            : <p className="aviso aviso-alerta">No se encontró una placa en la imagen
                {resultado.textoLeido ? <> (texto leído: «{resultado.textoLeido}»)</> : null}. Acerca la cámara o usa la digitación manual.</p>}
        </div>
      )}

      {error && <p className="aviso aviso-error" role="alert">{error}</p>}
    </div>
  )
}
