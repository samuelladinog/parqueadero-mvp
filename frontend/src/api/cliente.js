// Cliente HTTP del backend. Usa HTTP Basic (HU-06): las credenciales se guardan solo
// durante la sesión del navegador y se envían en cada petición.

const CLAVE_SESION = 'parqueadero.credenciales'

export const SEDE_ID = Number(import.meta.env.VITE_SEDE_ID ?? 1)

/** Error de la API con el ProblemDetail que responde el backend. */
export class ErrorApi extends Error {
  constructor(estado, problema) {
    super(problema?.detail ?? `Error ${estado}`)
    this.estado = estado
    this.problema = problema ?? {}
  }
}

function credencialesGuardadas() {
  try {
    return sessionStorage.getItem(CLAVE_SESION)
  } catch {
    return null
  }
}

function guardarCredenciales(valor) {
  try {
    if (valor) sessionStorage.setItem(CLAVE_SESION, valor)
    else sessionStorage.removeItem(CLAVE_SESION)
  } catch {
    // Sin almacenamiento de sesión: el usuario tendrá que volver a iniciar sesión al recargar.
  }
}

let credenciales = credencialesGuardadas()

async function peticion(ruta, { metodo = 'GET', cuerpo, autorizacion = credenciales } = {}) {
  // X-Requested-With evita que el navegador abra su propia ventana de usuario y clave ante un 401.
  const cabeceras = { Accept: 'application/json', 'X-Requested-With': 'XMLHttpRequest' }
  if (cuerpo !== undefined) cabeceras['Content-Type'] = 'application/json'
  if (autorizacion) cabeceras.Authorization = `Basic ${autorizacion}`

  const respuesta = await fetch(ruta, {
    method: metodo,
    headers: cabeceras,
    body: cuerpo === undefined ? undefined : JSON.stringify(cuerpo),
  })

  const texto = await respuesta.text()
  const datos = texto ? JSON.parse(texto) : null
  if (!respuesta.ok) throw new ErrorApi(respuesta.status, datos)
  return datos
}

/** Inicia sesión: valida las credenciales contra /api/auth/yo y devuelve nombre y rol. */
export async function iniciarSesion(correo, contrasena) {
  const token = btoa(unescape(encodeURIComponent(`${correo}:${contrasena}`)))
  const perfil = await peticion('/api/auth/yo', { autorizacion: token })
  credenciales = token
  guardarCredenciales(token)
  return perfil
}

/** Perfil de la sesión guardada, o null si no hay sesión o ya no es válida. */
export async function perfilActual() {
  if (!credenciales) return null
  try {
    return await peticion('/api/auth/yo')
  } catch (error) {
    // Solo un 401 invalida la sesión. Un error temporal (503, red caída) conserva las credenciales
    // y se propaga para que la interfaz ofrezca reintentar.
    if (error instanceof ErrorApi && error.estado === 401) {
      cerrarSesion()
      return null
    }
    throw error
  }
}

export function cerrarSesion() {
  credenciales = null
  guardarCredenciales(null)
}

const rutaIngresos = (sedeId) => `/api/sedes/${sedeId}/ingresos`

export const ingresos = {
  /** Lectura de la cámara o del simulador: score de 0 a 1. */
  desdeCamara: (placa, score, sedeId = SEDE_ID) =>
    peticion(`${rutaIngresos(sedeId)}/camara`, { metodo: 'POST', cuerpo: { plate: placa, score } }),

  /** Placa digitada por el operador sin lectura previa. */
  manual: (placa, sedeId = SEDE_ID) =>
    peticion(`${rutaIngresos(sedeId)}/manual`, { metodo: 'POST', cuerpo: { placa } }),

  /** Lectura dudosa confirmada o corregida por el operador (HU-03). */
  validada: (placaLeida, placaConfirmada, confianza, sedeId = SEDE_ID) =>
    peticion(`${rutaIngresos(sedeId)}/validacion`, {
      metodo: 'POST',
      cuerpo: { placaLeida, placaConfirmada, confianza },
    }),
}
