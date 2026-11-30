// Lectura de placas con Tesseract.js (OCR en el navegador, sin enviar la imagen a ningún servidor).
import Tesseract from 'tesseract.js'
import { buscarPlaca } from './placas'

const { createWorker, PSM } = Tesseract
const RUTA = `${import.meta.env.BASE_URL}ocr`
const ANCHO_TRABAJO = 1200

let trabajador = null

/** Crea una sola vez el lector OCR (la primera lectura tarda unos segundos mientras carga). */
async function obtenerTrabajador() {
  if (!trabajador) {
    trabajador = createWorker('eng', 1, {
      workerPath: `${RUTA}/worker.min.js`,
      corePath: RUTA,
      langPath: RUTA,
    }).then(async (w) => {
      await w.setParameters({
        tessedit_char_whitelist: 'ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789 -',
        // Un solo bloque de texto: con el fondo ya borrado, es el modo que mejor lee la placa.
        tessedit_pageseg_mode: PSM.SINGLE_BLOCK,
      })
      return w
    }).catch((e) => {
      trabajador = null
      throw e
    })
  }
  return trabajador
}

/** Umbral de Otsu: el tono que mejor separa los caracteres oscuros del fondo claro. */
function umbralOtsu(histograma, total) {
  let suma = 0
  for (let i = 0; i < 256; i++) suma += i * histograma[i]
  let sumaFondo = 0, pesoFondo = 0, mejor = 0, umbral = 127
  for (let i = 0; i < 256; i++) {
    pesoFondo += histograma[i]
    if (pesoFondo === 0) continue
    const pesoFrente = total - pesoFondo
    if (pesoFrente === 0) break
    sumaFondo += i * histograma[i]
    const mediaFondo = sumaFondo / pesoFondo
    const mediaFrente = (suma - sumaFondo) / pesoFrente
    const varianza = pesoFondo * pesoFrente * (mediaFondo - mediaFrente) ** 2
    if (varianza > mejor) { mejor = varianza; umbral = i }
  }
  return umbral
}

/**
 * Prepara la imagen para el OCR: la escala, la pasa a escala de grises y la deja en blanco y negro.
 * Las placas colombianas son amarillas con letras negras. El amarillo casi no tiene azul, así que se
 * usa solo el promedio de rojo y verde: el fondo amarillo (o blanco) queda claro y las letras, oscuras.
 * @param {CanvasImageSource} fuente imagen, foto o cuadro de video
 * @returns {HTMLCanvasElement} imagen procesada
 */
export function prepararImagen(fuente, anchoOriginal, altoOriginal) {
  const escala = ANCHO_TRABAJO / anchoOriginal
  const lienzo = document.createElement('canvas')
  lienzo.width = ANCHO_TRABAJO
  lienzo.height = Math.round(altoOriginal * escala)
  const ctx = lienzo.getContext('2d', { willReadFrequently: true })
  ctx.drawImage(fuente, 0, 0, lienzo.width, lienzo.height)
  const datos = ctx.getImageData(0, 0, lienzo.width, lienzo.height)
  const px = datos.data
  const histograma = new Array(256).fill(0)
  for (let i = 0; i < px.length; i += 4) {
    const gris = Math.round((px[i] + px[i + 1]) / 2)
    px[i] = gris
    histograma[gris]++
  }
  const umbral = umbralOtsu(histograma, px.length / 4)
  const oscuro = new Uint8Array(px.length / 4)
  for (let i = 0; i < oscuro.length; i++) oscuro[i] = px[i * 4] > umbral ? 0 : 1
  borrarFondo(oscuro, lienzo.width, lienzo.height)
  for (let i = 0; i < oscuro.length; i++) {
    const valor = oscuro[i] ? 0 : 255
    px[i * 4] = px[i * 4 + 1] = px[i * 4 + 2] = valor
  }
  ctx.putImageData(datos, 0, 0)
  return lienzo
}

/**
 * Pinta de blanco todo lo oscuro que toca los bordes de la imagen (el carro, la calle, la sombra).
 * Las letras quedan dentro del fondo claro de la placa, así que no se tocan.
 */
function borrarFondo(oscuro, ancho, alto) {
  const pila = []
  const empujar = (x, y) => { if (oscuro[y * ancho + x]) pila.push(y * ancho + x) }
  for (let x = 0; x < ancho; x++) { empujar(x, 0); empujar(x, alto - 1) }
  for (let y = 0; y < alto; y++) { empujar(0, y); empujar(ancho - 1, y) }
  while (pila.length) {
    const i = pila.pop()
    if (!oscuro[i]) continue
    oscuro[i] = 0
    const x = i % ancho
    if (x > 0 && oscuro[i - 1]) pila.push(i - 1)
    if (x < ancho - 1 && oscuro[i + 1]) pila.push(i + 1)
    if (i >= ancho && oscuro[i - ancho]) pila.push(i - ancho)
    if (i + ancho < oscuro.length && oscuro[i + ancho]) pila.push(i + ancho)
  }
}

/**
 * Lee la placa de una imagen.
 * @returns {Promise<{placa: string, tipo: string, confianza: number, textoLeido: string, imagen: string} | {placa: null, textoLeido: string, imagen: string}>}
 *          la placa encontrada con su confianza de 0 a 100, o placa null si no se encontró
 */
export async function leerPlaca(fuente, ancho, alto) {
  const procesada = prepararImagen(fuente, ancho, alto)
  const w = await obtenerTrabajador()
  const { data } = await w.recognize(procesada, {}, { blocks: true, text: true })
  const lineas = (data.blocks ?? [])
    .flatMap((b) => b.paragraphs ?? [])
    .flatMap((p) => p.lines ?? [])
    .map((l) => ({ texto: l.text, confianza: l.confidence }))
  if (lineas.length === 0) lineas.push({ texto: data.text, confianza: data.confidence })
  const encontrada = buscarPlaca(lineas)
  const textoLeido = (data.text ?? '').replace(/\s+/g, ' ').trim()
  const imagen = procesada.toDataURL('image/png')
  return encontrada ? { ...encontrada, textoLeido, imagen } : { placa: null, textoLeido, imagen }
}
