-- init.sql
-- Base de datos inicial para el Sistema de Gestión de Reservas - Trattoria Da Noi

-- Crear tablas si no existen
CREATE TABLE IF NOT EXISTS zonas (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(50) UNIQUE NOT NULL,
    descripcion VARCHAR(255),
    capacidad_total INT NOT NULL
);

CREATE TABLE IF NOT EXISTS mesas (
    id BIGSERIAL PRIMARY KEY,
    numero_mesa INT UNIQUE NOT NULL,
    capacidad INT NOT NULL,
    zona_id BIGINT REFERENCES zonas(id) ON DELETE CASCADE,
    activa BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS usuarios (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    rol VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS reservas (
    id BIGSERIAL PRIMARY KEY,
    cliente_nombre VARCHAR(255) NOT NULL,
    cliente_telefono VARCHAR(50) NOT NULL,
    cliente_email VARCHAR(255),
    fecha_hora TIMESTAMP NOT NULL,
    mesa_id BIGINT REFERENCES mesas(id) ON DELETE CASCADE,
    unirse_club BOOLEAN DEFAULT FALSE,
    preselecciona_gnocchi BOOLEAN DEFAULT FALSE,
    estado VARCHAR(50) NOT NULL,
    creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Semilla de Zonas
INSERT INTO zonas (nombre, descripcion, capacidad_total) VALUES
('COMEDOR_NONNA', 'Comedor de la Nonna (Zona Histórica de madera noble, requiere confirmación staff)', 6),
('SALON_PRINCIPAL', 'Salón Principal (Zona de Arte rodeado de obras artísticas)', 12),
('TERRAZA_EMPORIO', 'Terraza y Emporio (Zona Exterior conectada al Emporio)', 8)
ON CONFLICT (nombre) DO NOTHING;

-- Semilla de Mesas
-- Comedor de la Nonna (ID 1, Mesas 1 a 6)
INSERT INTO mesas (numero_mesa, capacidad, zona_id, activa) VALUES
(1, 2, 1, TRUE),
(2, 2, 1, TRUE),
(3, 4, 1, TRUE),
(4, 4, 1, TRUE),
(5, 6, 1, TRUE),
(6, 6, 1, TRUE)
ON CONFLICT (numero_mesa) DO NOTHING;

-- Salón Principal (ID 2, Mesas 7 a 18)
INSERT INTO mesas (numero_mesa, capacidad, zona_id, activa) VALUES
(7, 2, 2, TRUE),
(8, 2, 2, TRUE),
(9, 2, 2, TRUE),
(10, 2, 2, TRUE),
(11, 2, 2, TRUE),
(12, 2, 2, TRUE),
(13, 4, 2, TRUE),
(14, 4, 2, TRUE),
(15, 4, 2, TRUE),
(16, 4, 2, TRUE),
(17, 6, 2, TRUE),
(18, 6, 2, TRUE)
ON CONFLICT (numero_mesa) DO NOTHING;

-- Terraza y Emporio (ID 3, Mesas 19 a 26)
INSERT INTO mesas (numero_mesa, capacidad, zona_id, activa) VALUES
(19, 2, 3, TRUE),
(20, 2, 3, TRUE),
(21, 2, 3, TRUE),
(22, 2, 3, TRUE),
(23, 4, 3, TRUE),
(24, 4, 3, TRUE),
(25, 4, 3, TRUE),
(26, 4, 3, TRUE)
ON CONFLICT (numero_mesa) DO NOTHING;

-- Semilla de Usuarios Staff (Contraseñas con BCrypt: admin123, recepcion123, admin1234)
-- El backend también tiene un inicializador por seguridad
INSERT INTO usuarios (nombre, email, password, rol) VALUES
('Administrador', 'admin@danoi.cl', '$2a$10$UoWn6eWwR4CgL/qZ5cO66Ox2c71JqXmS6tP2L0RkWXo.6q6r/R7.e', 'ADMIN'),
('Recepcionista', 'recepcion@danoi.cl', '$2a$10$KqU6M24pPDrR1Y7oE6f19eL3F3X/U.C24.R.a98qXp.P6q6r/R7.e', 'RECEPCIONISTA'),
('Administrador Secundario', 'admin1@danoi.cl', '$2a$10$d6i47D2dG5B3R4T7y9O.C.o/F5y.Qk08H91bL5e4q6r/R7.e', 'ADMIN')
ON CONFLICT (email) DO NOTHING;

