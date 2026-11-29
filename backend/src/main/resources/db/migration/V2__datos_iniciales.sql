-- Datos iniciales para operar y demostrar el MVP en una sede.
-- Las credenciales son de PRUEBA (documentadas en el README y el manual de instalación);
-- en producción se crean usuarios propios y se eliminan estos.

-- Sede principal con umbral de confianza de 85 (escala 0 a 100)
INSERT INTO sede (nombre, direccion, umbral_confianza, activa)
VALUES ('Sede Principal', 'Calle 1 # 1-1, Manizales', 85.00, TRUE);

-- Usuarios de prueba (contraseñas cifradas con BCrypt)
--   admin@parqueadero.local    / Admin2026*     (ADMIN)
--   operador@parqueadero.local / Operador2026*  (OPERADOR)
INSERT INTO usuario (sede_id, nombre, correo, password_hash, rol, activo)
SELECT id, 'Administrador', 'admin@parqueadero.local',
       '$2a$10$658GhNv98oDAiclojat3yulhSf8UDAJNKhZu4zZrKumOVvMKelROu', 'ADMIN', TRUE
FROM sede WHERE nombre = 'Sede Principal';

INSERT INTO usuario (sede_id, nombre, correo, password_hash, rol, activo)
SELECT id, 'Operador de carril', 'operador@parqueadero.local',
       '$2a$10$n3Uqb87N9t7vpmKZ6UUCEOzdwnQO1wWoiMm0gPs6vCKjnlMqCyAju', 'OPERADOR', TRUE
FROM sede WHERE nombre = 'Sede Principal';

-- Tarifas: franja diurna 06:00-18:00 y nocturna 18:00-06:00 (cruza la medianoche).
-- RN-02: la nocturna es menor que la diurna. RN-01: la moto tiene tarifa $0.
INSERT INTO tarifa (sede_id, nombre, tipo_vehiculo, franja, hora_inicio, hora_fin, valor, activa)
SELECT s.id, t.nombre, t.tipo_vehiculo, t.franja, t.hora_inicio, t.hora_fin, t.valor, TRUE
FROM sede s
CROSS JOIN (VALUES
    ('Carro diurna',   'CARRO', 'DIURNA',   TIME '06:00', TIME '18:00', 10000.00),
    ('Carro nocturna', 'CARRO', 'NOCTURNA', TIME '18:00', TIME '06:00',  8000.00),
    ('Moto diurna',    'MOTO',  'DIURNA',   TIME '06:00', TIME '18:00',     0.00),
    ('Moto nocturna',  'MOTO',  'NOCTURNA', TIME '18:00', TIME '06:00',     0.00)
) AS t(nombre, tipo_vehiculo, franja, hora_inicio, hora_fin, valor)
WHERE s.nombre = 'Sede Principal';

-- Cupos: 5 de carro y 2 de moto (pocos a propósito para poder mostrar "LLENO" en la demo)
INSERT INTO cupo (sede_id, codigo, tipo_vehiculo, estado)
SELECT s.id, c.codigo, c.tipo_vehiculo, 'DISPONIBLE'
FROM sede s
CROSS JOIN (VALUES
    ('C-01', 'CARRO'), ('C-02', 'CARRO'), ('C-03', 'CARRO'), ('C-04', 'CARRO'), ('C-05', 'CARRO'),
    ('M-01', 'MOTO'),  ('M-02', 'MOTO')
) AS c(codigo, tipo_vehiculo)
WHERE s.nombre = 'Sede Principal';
