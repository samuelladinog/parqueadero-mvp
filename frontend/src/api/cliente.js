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

const rutaSalidas = (sedeId) => `/api/sedes/${sedeId}/salidas`

/** Carril de salida (HU-09): responde { abre, motivo, placa, evento }. */
export const salidas = {
  desdeCamara: (placa, score, sedeId = SEDE_ID) =>
    peticion(`${rutaSalidas(sedeId)}/camara`, { metodo: 'POST', cuerpo: { plate: placa, score } }),
  manual: (placa, sedeId = SEDE_ID) =>
    peticion(`${rutaSalidas(sedeId)}/manual`, { metodo: 'POST', cuerpo: { placa } }),
  validada: (placaLeida, placaConfirmada, confianza, sedeId = SEDE_ID) =>
    peticion(`${rutaSalidas(sedeId)}/validacion`, {
      metodo: 'POST',
      cuerpo: { placaLeida, placaConfirmada, confianza },
    }),
}

/** Caja (HU-07 y HU-08). */
export const caja = {
  /**
   * Cobro que atiende la caja: la deuda pendiente más reciente de cualquier día o, si no hay, el cobro de hoy.
   * null (204) si la placa no debe nada ni tiene cobro hoy.
   */
  cobroPorAtender: (placa, sedeId = SEDE_ID) =>
    peticion(`/api/sedes/${sedeId}/cobros/caja?placa=${encodeURIComponent(placa)}`),

  /** Pago en efectivo idempotente: la misma clave nunca cobra dos veces. */
  pagarEnEfectivo: (cobroId, claveIdempotencia, sedeId = SEDE_ID) =>
    peticion(`/api/sedes/${sedeId}/cobros/${cobroId}/pago`, { metodo: 'POST', cuerpo: { claveIdempotencia } }),
}

/** Tarifas de la sede (HU-05, solo ADMIN). */
export const tarifas = {
  listar: (sedeId = SEDE_ID) => peticion(`/api/admin/sedes/${sedeId}/tarifas`),
  configurar: (tipo, franja, datos, sedeId = SEDE_ID) =>
    peticion(`/api/admin/sedes/${sedeId}/tarifas/${tipo}/${franja}`, { metodo: 'PUT', cuerpo: datos }),
}

function filtros(valores) {
  const parametros = new URLSearchParams()
  Object.entries(valores).forEach(([clave, valor]) => { if (valor) parametros.set(clave, valor) })
  const texto = parametros.toString()
  return texto ? `?${texto}` : ''
}

/** Consultas del administrador (HU-10): responden { mensaje, total, registros }. */
export const consultas = {
  eventos: (placa, fecha) => peticion(`/api/admin/eventos${filtros({ placa, fecha })}`),
  cobros: (placa, fecha, estado) => peticion(`/api/admin/cobros${filtros({ placa, fecha, estado })}`),
}

/** Texto de error para mostrar al operador a partir de cualquier fallo de la API. */
export function mensajeDeError(error, accion = 'hacer esta operación') {
  if (error instanceof ErrorApi && error.estado === 403) return `Tu usuario no tiene permiso para ${accion}.`
  if (error instanceof ErrorApi) return error.message
  return 'No se pudo conectar con el servidor.'
}

const formatoPesos = new Intl.NumberFormat('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 })
const formatoFechaHora = new Intl.DateTimeFormat('es-CO', { dateStyle: 'short', timeStyle: 'short' })

export const pesos = (valor) => formatoPesos.format(Number(valor))
export const fechaHora = (texto) => (texto ? formatoFechaHora.format(new Date(texto)) : '—')
