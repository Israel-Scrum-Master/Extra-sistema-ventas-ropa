-- ============================================================
-- Sistema de Ventas de Ropa - Esquema de Base de Datos
-- Base de Datos: PostgreSQL
-- ============================================================

CREATE DATABASE IF NOT EXISTS ventas_ropa;

\c ventas_ropa;

-- Tabla de Productos
CREATE TABLE IF NOT EXISTS productos (
    id          SERIAL PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    descripcion TEXT,
    precio      NUMERIC(10, 2) NOT NULL CHECK (precio > 0),
    stock       INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0),
    creado_en   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla de Ventas (encabezado)
CREATE TABLE IF NOT EXISTS ventas (
    id          SERIAL PRIMARY KEY,
    fecha       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    subtotal    NUMERIC(10, 2) NOT NULL,
    iva         NUMERIC(10, 2) NOT NULL,
    total       NUMERIC(10, 2) NOT NULL
);

-- Tabla de Detalle de Ventas (líneas)
CREATE TABLE IF NOT EXISTS detalle_ventas (
    id          SERIAL PRIMARY KEY,
    venta_id    INTEGER NOT NULL REFERENCES ventas(id) ON DELETE CASCADE,
    producto_id INTEGER NOT NULL REFERENCES productos(id),
    cantidad    INTEGER NOT NULL CHECK (cantidad > 0),
    precio_unit NUMERIC(10, 2) NOT NULL,
    subtotal    NUMERIC(10, 2) NOT NULL
);

-- Datos de ejemplo
INSERT INTO productos (nombre, descripcion, precio, stock) VALUES
    ('Playera Básica',  'Playera de algodón 100%, disponible en varios colores', 199.00, 50),
    ('Jeans Slim Fit',  'Pantalón de mezclilla corte slim, talla 30-38',          699.00, 30),
    ('Sudadera Hoodie', 'Sudadera con capucha, algodón/poliéster',                 449.00, 25),
    ('Vestido Casual',  'Vestido de verano, tela ligera floral',                   549.00, 20),
    ('Chamarra Bomber', 'Chamarra estilo bomber, forro interior',                  899.00, 15);
