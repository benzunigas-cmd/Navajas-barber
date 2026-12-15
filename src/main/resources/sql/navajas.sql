-- Navajas barbershop - script de creación (SQLite)
-- La aplicación lo ejecuta sola al abrir. Solo crea lo que aún no existe.
CREATE TABLE IF NOT EXISTS clientes (
    id_cliente INTEGER PRIMARY KEY AUTOINCREMENT,
    rut        TEXT NOT NULL UNIQUE COLLATE NOCASE,
    nombre     TEXT NOT NULL CHECK (length(nombre) BETWEEN 1 AND 80),
    telefono   TEXT NOT NULL CHECK (length(telefono) = 9)
);

-- Datos comunes a todos los servicios. El monto NO se guarda: se calcula en Java.
CREATE TABLE IF NOT EXISTS servicios (
    codigo     TEXT NOT NULL PRIMARY KEY CHECK (codigo GLOB 'SRV-[0-9][0-9][0-9]'),
    id_cliente INTEGER NOT NULL REFERENCES clientes(id_cliente),
    tipo       TEXT NOT NULL CHECK (tipo IN ('Corte','Detalle','Extra')),
    fecha_hora TEXT NOT NULL,
    estado     TEXT NOT NULL DEFAULT 'Registrado'
               CHECK (estado IN ('Registrado','En_Atencion','Listo_Cobro','Cobrado')),
    imagen     BLOB NOT NULL
);

CREATE TABLE IF NOT EXISTS servicio_corte (
    codigo         TEXT NOT NULL PRIMARY KEY REFERENCES servicios(codigo) ON DELETE CASCADE,
    estilo_corte   TEXT NOT NULL CHECK (estilo_corte IN ('Clasico','Fade','Escolar')),
    incluye_lavado INTEGER NOT NULL CHECK (incluye_lavado IN (0, 1)),
    adicional      TEXT NOT NULL DEFAULT 'Ninguno' CHECK (adicional IN ('Ninguno','Barba','Cejas'))
);

CREATE TABLE IF NOT EXISTS servicio_detalle (
    codigo       TEXT NOT NULL PRIMARY KEY REFERENCES servicios(codigo) ON DELETE CASCADE,
    tipo_detalle TEXT NOT NULL CHECK (tipo_detalle IN ('Barba','Cejas','Visos'))
);

CREATE TABLE IF NOT EXISTS servicio_extra (
    codigo         TEXT NOT NULL PRIMARY KEY REFERENCES servicios(codigo) ON DELETE CASCADE,
    concepto_extra TEXT NOT NULL CHECK (concepto_extra IN ('Cafe','Bebida')),
    cantidad       INTEGER NOT NULL CHECK (cantidad BETWEEN 1 AND 10)
);

-- Clientes ficticios para probar
INSERT OR IGNORE INTO clientes (rut, nombre, telefono) VALUES
    ('11111111-1', 'Cliente de Prueba Uno', '911111111'),
    ('22222222-2', 'Cliente de Prueba Dos', '922222222');
