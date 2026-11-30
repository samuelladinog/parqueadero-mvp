// Pruebas de la búsqueda de placas en el texto del OCR. Se ejecutan con `npm test` (node:test, sin dependencias).
import { test } from 'node:test'
import assert from 'node:assert/strict'
import { ajustarAFormato, buscarPlaca, PENALIZACION_POR_CORRECCION } from './placas.js'

const linea = (texto, confianza = 90) => [{ texto, confianza }]

test('encuentra una placa de carro bien leída y conserva la confianza', () => {
  assert.deepEqual(buscarPlaca(linea('ABC 123')), { placa: 'ABC123', tipo: 'CARRO', confianza: 90, correcciones: 0 })
})

test('encuentra una placa de moto', () => {
  const r = buscarPlaca(linea('XYZ-12A'))
  assert.equal(r.placa, 'XYZ12A')
  assert.equal(r.tipo, 'MOTO')
})

test('ignora el nombre de la ciudad que aparece debajo de la placa', () => {
  const r = buscarPlaca([{ texto: 'KDM 457', confianza: 88 }, { texto: 'MANIZALES', confianza: 80 }])
  assert.equal(r.placa, 'KDM457')
})

test('corrige confusiones típicas del OCR y baja la confianza por cada corrección', () => {
  const r = buscarPlaca(linea('A8C 1Z3', 95))
  assert.equal(r.placa, 'ABC123')
  assert.equal(r.correcciones, 2)
  assert.equal(r.confianza, 95 - 2 * PENALIZACION_POR_CORRECCION)
})

test('prefiere la lectura que necesita menos correcciones', () => {
  const r = buscarPlaca([{ texto: 'MANIZA', confianza: 99 }, { texto: 'GHI789', confianza: 70 }])
  assert.equal(r.placa, 'GHI789')
})

test('devuelve null si no hay nada parecido a una placa', () => {
  assert.equal(buscarPlaca(linea('PARQUEADERO')), null)
  assert.equal(buscarPlaca(linea('')), null)
})

test('ajustarAFormato rechaza caracteres que no se pueden corregir', () => {
  assert.equal(ajustarAFormato('ABC1X3', 'LLLDDD'), null)
  assert.deepEqual(ajustarAFormato('ABC12D', 'LLLDDL'), { placa: 'ABC12D', correcciones: 0 })
})
