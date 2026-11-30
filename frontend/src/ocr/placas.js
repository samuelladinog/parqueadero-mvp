// Reglas para encontrar una placa colombiana dentro del texto que devuelve el OCR.
// Son funciones puras (sin navegador), para poder probarlas por separado.

/** Formatos de placa: carro ABC123 y moto ABC12D (L = letra, D = dígito). */
export const FORMATOS = [
  { tipo: 'CARRO', patron: 'LLLDDD' },
  { tipo: 'MOTO', patron: 'LLLDDL' },
]

// Confusiones típicas del OCR: en una posición de letra, un dígito se lee como la letra parecida
// y en una posición de dígito, al revés.
const DIGITO_A_LETRA = { 0: 'O', 1: 'I', 2: 'Z', 4: 'A', 5: 'S', 6: 'G', 7: 'T', 8: 'B' }
const LETRA_A_DIGITO = { O: '0', Q: '0', D: '0', I: '1', L: '1', Z: '2', S: '5', G: '6', T: '7', B: '8' }

/** Penalización de confianza por cada carácter corregido (en puntos de 0 a 100). */
export const PENALIZACION_POR_CORRECCION = 12

/** Con más correcciones que estas, el texto se descarta: probablemente no es una placa (por ejemplo, el nombre de la ciudad). */
export const MAXIMO_CORRECCIONES = 2

/**
 * Ajusta seis caracteres a un formato de placa corrigiendo las confusiones típicas.
 * @returns {{placa: string, correcciones: number} | null} la placa o null si no encaja
 */
export function ajustarAFormato(seis, patron) {
  let placa = ''
  let correcciones = 0
  for (let i = 0; i < patron.length; i++) {
    const c = seis[i]
    if (patron[i] === 'L') {
      if (/[A-Z]/.test(c)) placa += c
      else if (DIGITO_A_LETRA[c]) { placa += DIGITO_A_LETRA[c]; correcciones++ }
      else return null
    } else if (/[0-9]/.test(c)) {
      placa += c
    } else if (LETRA_A_DIGITO[c]) {
      placa += LETRA_A_DIGITO[c]; correcciones++
    } else {
      return null
    }
  }
  return { placa, correcciones }
}

/**
 * Busca la mejor placa dentro de las líneas leídas por el OCR.
 * Recorre cada línea en ventanas de seis caracteres y se queda con la que necesita menos
 * correcciones y tiene mayor confianza.
 *
 * @param {{texto: string, confianza: number}[]} lineas texto de cada línea y su confianza (0 a 100)
 * @returns {{placa: string, tipo: string, confianza: number, correcciones: number} | null}
 */
export function buscarPlaca(lineas) {
  let mejor = null
  for (const { texto, confianza } of lineas) {
    const limpio = (texto ?? '').toUpperCase().replace(/[^A-Z0-9]/g, '')
    for (let i = 0; i + 6 <= limpio.length; i++) {
      const seis = limpio.slice(i, i + 6)
      for (const { tipo, patron } of FORMATOS) {
        const ajuste = ajustarAFormato(seis, patron)
        if (!ajuste || ajuste.correcciones > MAXIMO_CORRECCIONES) continue
        const valor = Math.max(0, Math.min(100,
          Math.round(confianza) - ajuste.correcciones * PENALIZACION_POR_CORRECCION))
        const candidato = { placa: ajuste.placa, tipo, confianza: valor, correcciones: ajuste.correcciones }
        if (!mejor || candidato.correcciones < mejor.correcciones
            || (candidato.correcciones === mejor.correcciones && candidato.confianza > mejor.confianza)) {
          mejor = candidato
        }
      }
    }
  }
  return mejor
}
