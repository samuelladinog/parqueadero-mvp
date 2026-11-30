// Copia a public/ocr los archivos que Tesseract.js carga en el navegador (worker, motor WebAssembly
// y datos del idioma). Así la lectura de placas funciona sin depender de un CDN externo.
// Se ejecuta solo antes de `npm run dev` y `npm run build`.
import { copyFileSync, mkdirSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const raiz = join(dirname(fileURLToPath(import.meta.url)), '..')
const modulos = join(raiz, 'node_modules')
const destino = join(raiz, 'public', 'ocr')

const archivos = [
  ['tesseract.js/dist/worker.min.js', 'worker.min.js'],
  ['tesseract.js-core/tesseract-core-lstm.wasm.js', 'tesseract-core-lstm.wasm.js'],
  ['tesseract.js-core/tesseract-core-simd-lstm.wasm.js', 'tesseract-core-simd-lstm.wasm.js'],
  ['tesseract.js-core/tesseract-core-relaxedsimd-lstm.wasm.js', 'tesseract-core-relaxedsimd-lstm.wasm.js'],
  ['@tesseract.js-data/eng/4.0.0_best_int/eng.traineddata.gz', 'eng.traineddata.gz'],
]

mkdirSync(destino, { recursive: true })
for (const [origen, nombre] of archivos) {
  copyFileSync(join(modulos, origen), join(destino, nombre))
}
console.log(`OCR: ${archivos.length} archivos copiados a public/ocr`)
