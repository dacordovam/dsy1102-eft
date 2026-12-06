CREATE DATABASE IF NOT EXISTS embotelladora_los_andes CHARACTER SET utf8mb4 COLLATE utf8mb4_bin;
USE embotelladora_los_andes;

CREATE TABLE IF NOT EXISTS producto (
    codigo VARCHAR(40) PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    precio DECIMAL(14,4) NOT NULL CHECK (precio > 0),
    stock INT NOT NULL CHECK (stock >= 0),
    volumen_ml INT NOT NULL CHECK (volumen_ml > 0),
    categoria VARCHAR(16) NOT NULL CHECK (categoria IN ('Carbonatada', 'Natural', 'Agua')),
    gasificacion DECIMAL(8,4),
    sabor VARCHAR(120),
    porcentaje_fruta DECIMAL(8,4),
    conservantes BOOLEAN,
    tipo_agua VARCHAR(16),
    origen VARCHAR(120),
    CHECK (
        (categoria = 'Carbonatada' AND gasificacion IS NOT NULL AND sabor IS NOT NULL
            AND porcentaje_fruta IS NULL AND conservantes IS NULL AND tipo_agua IS NULL AND origen IS NULL)
        OR (categoria = 'Natural' AND porcentaje_fruta IS NOT NULL AND conservantes IS NOT NULL
            AND gasificacion IS NULL AND sabor IS NULL AND tipo_agua IS NULL AND origen IS NULL)
        OR (categoria = 'Agua' AND tipo_agua IS NOT NULL AND tipo_agua IN ('purificada', 'mineral', 'saborizada')
            AND origen IS NOT NULL AND gasificacion IS NULL AND sabor IS NULL
            AND porcentaje_fruta IS NULL AND conservantes IS NULL)
    )
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cliente (
    rut VARCHAR(25) PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    telefono VARCHAR(40) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS despacho (
    numero VARCHAR(40) PRIMARY KEY,
    fecha DATE NOT NULL,
    cliente_rut VARCHAR(25) NOT NULL,
    estado VARCHAR(12) NOT NULL CHECK (estado IN ('PENDIENTE', 'CONFIRMADO', 'CANCELADO')),
    FOREIGN KEY (cliente_rut) REFERENCES cliente(rut) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detalle_despacho (
    despacho_numero VARCHAR(40) NOT NULL,
    producto_codigo VARCHAR(40) NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    precio_unitario DECIMAL(14,4) NOT NULL CHECK (precio_unitario > 0),
    PRIMARY KEY (despacho_numero, producto_codigo),
    FOREIGN KEY (despacho_numero) REFERENCES despacho(numero) ON DELETE CASCADE,
    FOREIGN KEY (producto_codigo) REFERENCES producto(codigo) ON DELETE RESTRICT
) ENGINE=InnoDB;
