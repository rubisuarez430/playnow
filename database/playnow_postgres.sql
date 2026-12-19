-- =============================================================
-- Proyecto: PlayNow - Plataforma web de subastas en linea
-- Script de la base de datos para PostgreSQL
-- (Modelo disenado en MySQL Workbench - guia 6)
-- Version 2: categoria del producto y datos de prueba con fechas
-- relativas, para que las subastas esten activas al cargar el script.
-- =============================================================
-- Ejecutar primero, conectado a la base postgres:
--   CREATE DATABASE playnow;
-- Luego conectarse a la base playnow y ejecutar el resto.
-- =============================================================

-- Las fechas de los datos de prueba se guardan en hora de Colombia
SET TIME ZONE 'America/Bogota';

DROP TABLE IF EXISTS sugerencia_ia, notificacion, puja, subasta, producto, usuario CASCADE;

-- Tabla usuario
CREATE TABLE usuario (
    id_usuario        INTEGER       GENERATED ALWAYS AS IDENTITY,
    nombres           VARCHAR(100)  NOT NULL,
    apellidos         VARCHAR(100)  NOT NULL,
    correo            VARCHAR(150)  NOT NULL,
    contrasena_hash   VARCHAR(255)  NOT NULL,
    fecha_nacimiento  DATE          NOT NULL,
    rol               VARCHAR(20)   NOT NULL DEFAULT 'cliente',
    bloqueado         BOOLEAN       NOT NULL DEFAULT FALSE,
    fecha_registro    TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_usuario PRIMARY KEY (id_usuario),
    CONSTRAINT uq_usuario_correo UNIQUE (correo),
    CONSTRAINT ck_usuario_rol CHECK (rol IN ('cliente', 'admin'))
);

-- Tabla producto
CREATE TABLE producto (
    id_producto        INTEGER        GENERATED ALWAYS AS IDENTITY,
    nombre             VARCHAR(150)   NOT NULL,
    descripcion        TEXT           NOT NULL,
    precio_inicial     NUMERIC(10,2)  NOT NULL,
    imagen_url         VARCHAR(255)   NOT NULL,
    categoria          VARCHAR(30)    NOT NULL DEFAULT 'otros',
    id_vendedor        INTEGER        NOT NULL,
    fecha_publicacion  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_producto PRIMARY KEY (id_producto),
    CONSTRAINT fk_producto_usuario FOREIGN KEY (id_vendedor)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT ck_producto_precio CHECK (precio_inicial > 0),
    CONSTRAINT ck_producto_categoria CHECK (categoria IN
        ('deportes', 'tecnologia', 'coleccion', 'hogar', 'moda', 'arte', 'otros'))
);

-- Tabla subasta
CREATE TABLE subasta (
    id_subasta         INTEGER        GENERATED ALWAYS AS IDENTITY,
    id_producto        INTEGER        NOT NULL,
    fecha_inicio       TIMESTAMP      NOT NULL,
    fecha_fin          TIMESTAMP      NOT NULL,
    incremento_minimo  NUMERIC(10,2)  NOT NULL,
    precio_actual      NUMERIC(10,2)  NOT NULL,
    estado             VARCHAR(20)    NOT NULL DEFAULT 'activa',
    id_ganador         INTEGER        NULL,
    CONSTRAINT pk_subasta PRIMARY KEY (id_subasta),
    CONSTRAINT fk_subasta_producto FOREIGN KEY (id_producto)
        REFERENCES producto (id_producto) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_subasta_usuario FOREIGN KEY (id_ganador)
        REFERENCES usuario (id_usuario) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT ck_subasta_fechas CHECK (fecha_fin > fecha_inicio),
    CONSTRAINT ck_subasta_incremento CHECK (incremento_minimo > 0),
    CONSTRAINT ck_subasta_estado CHECK (estado IN ('activa', 'finalizada'))
);

-- Tabla puja
CREATE TABLE puja (
    id_puja     INTEGER        GENERATED ALWAYS AS IDENTITY,
    id_subasta  INTEGER        NOT NULL,
    id_usuario  INTEGER        NOT NULL,
    monto       NUMERIC(10,2)  NOT NULL,
    fecha_hora  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_puja PRIMARY KEY (id_puja),
    CONSTRAINT fk_puja_subasta FOREIGN KEY (id_subasta)
        REFERENCES subasta (id_subasta) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_puja_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT ck_puja_monto CHECK (monto > 0)
);

-- Tabla notificacion
CREATE TABLE notificacion (
    id_notificacion  INTEGER       GENERATED ALWAYS AS IDENTITY,
    id_usuario       INTEGER       NOT NULL,
    tipo             VARCHAR(50)   NOT NULL,
    mensaje          VARCHAR(255)  NOT NULL,
    fecha_hora       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    leida            BOOLEAN       NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_notificacion PRIMARY KEY (id_notificacion),
    CONSTRAINT fk_notificacion_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE ON UPDATE CASCADE
);

-- Tabla sugerencia_ia
CREATE TABLE sugerencia_ia (
    id_sugerencia     INTEGER       GENERATED ALWAYS AS IDENTITY,
    id_usuario        INTEGER       NOT NULL,
    id_producto       INTEGER       NOT NULL,
    fecha_generacion  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    motivo            VARCHAR(255)  NULL,
    CONSTRAINT pk_sugerencia_ia PRIMARY KEY (id_sugerencia),
    CONSTRAINT fk_sugerencia_ia_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_sugerencia_ia_producto FOREIGN KEY (id_producto)
        REFERENCES producto (id_producto) ON DELETE CASCADE ON UPDATE CASCADE
);

-- Indices
CREATE INDEX idx_subasta_estado ON subasta (estado);
CREATE INDEX idx_puja_subasta_monto ON puja (id_subasta, monto);
CREATE INDEX idx_notificacion_usuario_leida ON notificacion (id_usuario, leida);

-- Datos de prueba (contrasena de todos los usuarios: 123456, cifrada con BCrypt)
INSERT INTO usuario (nombres, apellidos, correo, contrasena_hash, fecha_nacimiento, rol, bloqueado) VALUES
('Laura', 'Mendoza', 'laura.mendoza@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '1998-04-12', 'admin', FALSE),
('Andrés', 'Rojas', 'andres.rojas@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '2000-09-03', 'cliente', FALSE),
('Camila', 'Vargas', 'camila.vargas@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '2002-01-25', 'cliente', FALSE),
('Diego', 'Castro', 'diego.castro@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '1995-11-30', 'cliente', FALSE),
('Valentina', 'Ortiz', 'valentina.ortiz@correo.com', '$2a$10$770A/e/q1rqnRxwZBfQD1OzPHl7muf6OfFMLpFvWW0ovjGCDTpwDm', '1999-06-18', 'cliente', TRUE);

INSERT INTO producto (nombre, descripcion, precio_inicial, imagen_url, categoria, id_vendedor, fecha_publicacion) VALUES
('Bicicleta de montaña', 'Rin 29, marco de aluminio, cambios Shimano de 21 velocidades. Poco uso, siempre guardada bajo techo.', 850000.00, 'https://playnow.local/img/bicicleta.jpg', 'deportes', 2, NOW() - INTERVAL '3 days'),
('Consola de videojuegos', 'Incluye dos controles inalámbricos y tres juegos físicos. Funciona perfectamente.', 1200000.00, 'https://playnow.local/img/consola.jpg', 'tecnologia', 3, NOW() - INTERVAL '10 days'),
('Reloj de bolsillo antiguo', 'Reloj de colección de los años 50, mecanismo de cuerda revisado y funcionando.', 300000.00, 'https://playnow.local/img/reloj.jpg', 'coleccion', 2, NOW() - INTERVAL '1 day'),
('Lámpara de pie nórdica', 'Base de madera natural y pantalla de lino. Ideal para sala o estudio.', 180000.00, 'https://playnow.local/img/lampara.jpg', 'hogar', 4, NOW() - INTERVAL '2 days'),
('Chaqueta de cuero', 'Talla M, cuero genuino color café, forro interior acolchado.', 250000.00, 'https://playnow.local/img/chaqueta.jpg', 'moda', 3, NOW() - INTERVAL '1 day'),
('Cuadro al óleo', 'Paisaje de los Andes pintado a mano, 60 x 80 cm, con marco de madera.', 420000.00, 'https://playnow.local/img/cuadro.jpg', 'arte', 4, NOW() - INTERVAL '1 day'),
('Audífonos inalámbricos', 'Cancelación de ruido, 30 horas de batería, con estuche de carga.', 320000.00, 'https://playnow.local/img/audifonos.jpg', 'tecnologia', 2, NOW() - INTERVAL '6 hours');

INSERT INTO subasta (id_producto, fecha_inicio, fecha_fin, incremento_minimo, precio_actual, estado, id_ganador) VALUES
(1, NOW() - INTERVAL '1 day',   NOW() + INTERVAL '2 days 5 hours', 20000.00,  890000.00, 'activa', NULL),
(2, NOW() - INTERVAL '8 days',  NOW() - INTERVAL '2 days',         50000.00, 1300000.00, 'finalizada', 4),
(3, NOW() - INTERVAL '2 hours', NOW() + INTERVAL '4 days',         10000.00,  300000.00, 'activa', NULL),
(4, NOW() - INTERVAL '1 day',   NOW() + INTERVAL '50 minutes',     10000.00,  210000.00, 'activa', NULL),
(5, NOW() - INTERVAL '3 hours', NOW() + INTERVAL '1 day 3 hours',  15000.00,  265000.00, 'activa', NULL),
(6, NOW() - INTERVAL '5 hours', NOW() + INTERVAL '6 days',         25000.00,  420000.00, 'activa', NULL);

INSERT INTO puja (id_subasta, id_usuario, monto, fecha_hora) VALUES
(1, 3,  870000.00, NOW() - INTERVAL '20 hours'),
(1, 4,  890000.00, NOW() - INTERVAL '3 hours'),
(2, 2, 1250000.00, NOW() - INTERVAL '5 days'),
(2, 4, 1300000.00, NOW() - INTERVAL '3 days'),
(4, 2,  200000.00, NOW() - INTERVAL '10 hours'),
(4, 3,  210000.00, NOW() - INTERVAL '2 hours'),
(5, 4,  265000.00, NOW() - INTERVAL '1 hour');

INSERT INTO notificacion (id_usuario, tipo, mensaje, fecha_hora, leida) VALUES
(2, 'Puja superada', 'Tu puja en "Lámpara de pie nórdica" fue superada.', NOW() - INTERVAL '2 hours', FALSE),
(2, 'Subasta finalizada', 'La subasta de "Consola de videojuegos" finalizó. No fuiste el ganador.', NOW() - INTERVAL '2 days', TRUE),
(2, 'Nueva puja', 'Recibiste una puja de $890.000 en "Bicicleta de montaña".', NOW() - INTERVAL '3 hours', FALSE),
(3, 'Puja superada', 'Tu puja en "Bicicleta de montaña" fue superada.', NOW() - INTERVAL '3 hours', FALSE),
(4, 'Subasta ganada', '¡Ganaste la subasta de "Consola de videojuegos"!', NOW() - INTERVAL '2 days', TRUE);

INSERT INTO sugerencia_ia (id_usuario, id_producto, motivo) VALUES
(2, 6, 'Te gustan los artículos de colección y arte.'),
(2, 5, 'Popular entre usuarios con tus intereses.'),
(3, 3, 'Has participado en subastas de artículos de colección.'),
(4, 1, 'Productos similares a tus últimas pujas.');
