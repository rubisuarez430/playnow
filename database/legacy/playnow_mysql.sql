-- =============================================================
-- Proyecto: PlayNow - Plataforma web de subastas en linea
-- Evidencia: GA6-220501096-AA2-EV03 - Script bases de datos del proyecto
-- Motor: MySQL 8 (modelo fisico realizado en MySQL Workbench)
-- =============================================================

DROP DATABASE IF EXISTS playnow;
CREATE DATABASE playnow CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE playnow;

-- -------------------------------------------------------------
-- Tabla usuario
-- -------------------------------------------------------------
CREATE TABLE usuario (
    id_usuario       INT           NOT NULL AUTO_INCREMENT,
    nombres          VARCHAR(100)  NOT NULL,
    apellidos        VARCHAR(100)  NOT NULL,
    correo           VARCHAR(150)  NOT NULL,
    contrasena_hash  VARCHAR(255)  NOT NULL,
    fecha_nacimiento DATE          NOT NULL,
    rol              VARCHAR(20)   NOT NULL DEFAULT 'cliente',
    bloqueado        BOOLEAN       NOT NULL DEFAULT FALSE,
    fecha_registro   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_usuario PRIMARY KEY (id_usuario),
    CONSTRAINT uq_usuario_correo UNIQUE (correo),
    CONSTRAINT ck_usuario_rol CHECK (rol IN ('cliente', 'admin'))
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- Tabla producto
-- -------------------------------------------------------------
CREATE TABLE producto (
    id_producto     INT            NOT NULL AUTO_INCREMENT,
    nombre          VARCHAR(150)   NOT NULL,
    descripcion     TEXT           NOT NULL,
    precio_inicial  DECIMAL(10,2)  NOT NULL,
    imagen_url      VARCHAR(255)   NOT NULL,
    id_vendedor     INT            NOT NULL,
    fecha_publicacion DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_producto PRIMARY KEY (id_producto),
    CONSTRAINT fk_producto_usuario FOREIGN KEY (id_vendedor)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT ck_producto_precio CHECK (precio_inicial > 0)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- Tabla subasta
-- -------------------------------------------------------------
CREATE TABLE subasta (
    id_subasta         INT            NOT NULL AUTO_INCREMENT,
    id_producto        INT            NOT NULL,
    fecha_inicio       DATETIME       NOT NULL,
    fecha_fin          DATETIME       NOT NULL,
    incremento_minimo  DECIMAL(10,2)  NOT NULL,
    precio_actual      DECIMAL(10,2)  NOT NULL,
    estado             VARCHAR(20)    NOT NULL DEFAULT 'activa',
    id_ganador         INT            NULL,
    CONSTRAINT pk_subasta PRIMARY KEY (id_subasta),
    CONSTRAINT fk_subasta_producto FOREIGN KEY (id_producto)
        REFERENCES producto (id_producto) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_subasta_usuario FOREIGN KEY (id_ganador)
        REFERENCES usuario (id_usuario) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT ck_subasta_fechas CHECK (fecha_fin > fecha_inicio),
    CONSTRAINT ck_subasta_incremento CHECK (incremento_minimo > 0),
    CONSTRAINT ck_subasta_estado CHECK (estado IN ('activa', 'finalizada'))
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- Tabla puja
-- -------------------------------------------------------------
CREATE TABLE puja (
    id_puja     INT            NOT NULL AUTO_INCREMENT,
    id_subasta  INT            NOT NULL,
    id_usuario  INT            NOT NULL,
    monto       DECIMAL(10,2)  NOT NULL,
    fecha_hora  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_puja PRIMARY KEY (id_puja),
    CONSTRAINT fk_puja_subasta FOREIGN KEY (id_subasta)
        REFERENCES subasta (id_subasta) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_puja_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT ck_puja_monto CHECK (monto > 0)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- Tabla notificacion
-- -------------------------------------------------------------
CREATE TABLE notificacion (
    id_notificacion  INT           NOT NULL AUTO_INCREMENT,
    id_usuario       INT           NOT NULL,
    tipo             VARCHAR(50)   NOT NULL,
    mensaje          VARCHAR(255)  NOT NULL,
    fecha_hora       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    leida            BOOLEAN       NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_notificacion PRIMARY KEY (id_notificacion),
    CONSTRAINT fk_notificacion_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- Tabla sugerencia_ia
-- -------------------------------------------------------------
CREATE TABLE sugerencia_ia (
    id_sugerencia     INT           NOT NULL AUTO_INCREMENT,
    id_usuario        INT           NOT NULL,
    id_producto       INT           NOT NULL,
    fecha_generacion  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    motivo            VARCHAR(255)  NULL,
    CONSTRAINT pk_sugerencia_ia PRIMARY KEY (id_sugerencia),
    CONSTRAINT fk_sugerencia_ia_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_sugerencia_ia_producto FOREIGN KEY (id_producto)
        REFERENCES producto (id_producto) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- Indices de apoyo para las consultas mas frecuentes
-- -------------------------------------------------------------
CREATE INDEX idx_subasta_estado ON subasta (estado);
CREATE INDEX idx_puja_subasta_monto ON puja (id_subasta, monto);
CREATE INDEX idx_notificacion_usuario_leida ON notificacion (id_usuario, leida);

-- -------------------------------------------------------------
-- Datos de prueba
-- -------------------------------------------------------------
INSERT INTO usuario (nombres, apellidos, correo, contrasena_hash, fecha_nacimiento, rol) VALUES
('Laura', 'Mendoza', 'laura.mendoza@correo.com', '$2a$10$hashDePrueba01', '1998-04-12', 'admin'),
('Andres', 'Rojas', 'andres.rojas@correo.com', '$2a$10$hashDePrueba02', '2000-09-03', 'cliente'),
('Camila', 'Vargas', 'camila.vargas@correo.com', '$2a$10$hashDePrueba03', '2002-01-25', 'cliente'),
('Diego', 'Castro', 'diego.castro@correo.com', '$2a$10$hashDePrueba04', '1995-11-30', 'cliente');

INSERT INTO producto (nombre, descripcion, precio_inicial, imagen_url, id_vendedor) VALUES
('Bicicleta de montana', 'Rin 29, marco de aluminio, poco uso.', 850000.00, 'https://playnow.local/img/bicicleta.jpg', 2),
('Consola de videojuegos', 'Incluye dos controles y tres juegos.', 1200000.00, 'https://playnow.local/img/consola.jpg', 3),
('Reloj antiguo', 'Reloj de bolsillo de coleccion, funcionando.', 300000.00, 'https://playnow.local/img/reloj.jpg', 2);

INSERT INTO subasta (id_producto, fecha_inicio, fecha_fin, incremento_minimo, precio_actual, estado, id_ganador) VALUES
(1, '2026-12-01 08:00:00', '2026-12-10 20:00:00', 20000.00, 890000.00, 'activa', NULL),
(2, '2026-11-20 08:00:00', '2026-11-27 20:00:00', 50000.00, 1300000.00, 'finalizada', 4),
(3, '2026-12-02 10:00:00', '2026-12-12 18:00:00', 10000.00, 300000.00, 'activa', NULL);

INSERT INTO puja (id_subasta, id_usuario, monto, fecha_hora) VALUES
(1, 3, 870000.00, '2026-12-02 09:15:00'),
(1, 4, 890000.00, '2026-12-03 14:40:00'),
(2, 2, 1250000.00, '2026-11-22 16:05:00'),
(2, 4, 1300000.00, '2026-11-25 19:30:00');

INSERT INTO notificacion (id_usuario, tipo, mensaje, leida) VALUES
(3, 'Puja superada', 'Tu puja en Bicicleta de montana fue superada.', FALSE),
(4, 'Subasta ganada', 'Ganaste la subasta de Consola de videojuegos.', TRUE),
(3, 'Subasta finalizada', 'La subasta de Consola de videojuegos finalizo.', FALSE);

INSERT INTO sugerencia_ia (id_usuario, id_producto, motivo) VALUES
(3, 3, 'Has participado en subastas de articulos de coleccion.'),
(4, 1, 'Productos similares a tus ultimas pujas.');
