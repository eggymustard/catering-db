-- =====================================================================
-- BanqueteríaHub - Base de datos (MySQL 8 / MariaDB de XAMPP)
-- Crea la base de datos banqueteria, sus tablas y los datos de prueba.
-- Cada clase Java tiene su tabla: la tabla hija usa la misma llave
-- que la tabla padre (herencia "una tabla por clase").
-- Las columnas con listas cerradas usan COLLATE utf8mb4_bin para que
-- la base acepte exactamente los mismos textos que valida Java.
-- Todos los datos son ficticios.
-- =====================================================================

DROP DATABASE IF EXISTS banqueteria;
CREATE DATABASE banqueteria CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE banqueteria;

-- ----------------------------- CLIENTES -----------------------------

-- Clase padre Cliente: datos que tienen todos los clientes
CREATE TABLE cliente (
    rut       VARCHAR(10)   NOT NULL,
    telefono  VARCHAR(9)    NOT NULL,
    correo    VARCHAR(100)  NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT ck_cliente_rut CHECK (rut REGEXP '^[0-9]{7,8}-[0-9K]$'),
    CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$'),
    CONSTRAINT ck_cliente_correo CHECK (correo REGEXP '^[^@ ]+@[^@ ]+[.][^@ ]+$')
);

-- Clase hija ClientePersona
CREATE TABLE cliente_persona (
    rut       VARCHAR(10)  NOT NULL,
    nombre    VARCHAR(60)  NOT NULL,
    apellido  VARCHAR(60)  NOT NULL,
    CONSTRAINT pk_cliente_persona PRIMARY KEY (rut),
    CONSTRAINT fk_cliente_persona_cliente FOREIGN KEY (rut) REFERENCES cliente (rut) ON DELETE CASCADE
);

-- Clase hija ClienteEmpresa
CREATE TABLE cliente_empresa (
    rut              VARCHAR(10)   NOT NULL,
    razon_social     VARCHAR(100)  NOT NULL,
    nombre_contacto  VARCHAR(100)  NOT NULL,
    CONSTRAINT pk_cliente_empresa PRIMARY KEY (rut),
    CONSTRAINT fk_cliente_empresa_cliente FOREIGN KEY (rut) REFERENCES cliente (rut) ON DELETE CASCADE
);

-- ----------------------------- SERVICIOS ----------------------------

-- Clase padre ServicioBanqueteria: datos que tienen todos los servicios
CREATE TABLE servicio (
    codigo              VARCHAR(8)   NOT NULL,
    fecha_evento        DATE         NOT NULL,
    cantidad_invitados  INT          NOT NULL,
    comuna              VARCHAR(30)  COLLATE utf8mb4_bin NOT NULL,
    estado              VARCHAR(20)  COLLATE utf8mb4_bin NOT NULL,
    rut_cliente         VARCHAR(10)  NOT NULL,
    CONSTRAINT pk_servicio PRIMARY KEY (codigo),
    CONSTRAINT fk_servicio_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_servicio_codigo CHECK (codigo REGEXP '^(COC|BUF|MEN)-[0-9]{4}$'),
    CONSTRAINT ck_servicio_invitados CHECK (cantidad_invitados BETWEEN 10 AND 500),
    CONSTRAINT ck_servicio_comuna CHECK (comuna IN ('Viña del Mar', 'Valparaíso', 'Concón',
                                                    'Quilpué', 'Villa Alemana', 'Limache')),
    CONSTRAINT ck_servicio_estado CHECK (estado IN ('Cotizado', 'Confirmado', 'En preparacion', 'Realizado'))
);

-- Clase hija Coctel
CREATE TABLE coctel (
    codigo               VARCHAR(8)   NOT NULL,
    bocados_por_persona  INT          NOT NULL,
    tipo_bocado          VARCHAR(20)  COLLATE utf8mb4_bin NOT NULL,
    CONSTRAINT pk_coctel PRIMARY KEY (codigo),
    CONSTRAINT fk_coctel_servicio FOREIGN KEY (codigo) REFERENCES servicio (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_coctel_bocados CHECK (bocados_por_persona BETWEEN 6 AND 20),
    CONSTRAINT ck_coctel_tipo_bocado CHECK (tipo_bocado IN ('Canapés', 'Minis', 'Tapaditos', 'Brochetas'))
);

-- Clase hija Buffet
CREATE TABLE buffet (
    codigo               VARCHAR(8)  NOT NULL,
    cantidad_estaciones  INT         NOT NULL,
    incluye_postres      BOOLEAN     NOT NULL,
    CONSTRAINT pk_buffet PRIMARY KEY (codigo),
    CONSTRAINT fk_buffet_servicio FOREIGN KEY (codigo) REFERENCES servicio (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_buffet_estaciones CHECK (cantidad_estaciones BETWEEN 2 AND 8)
);

-- Clase hija MenuServido
CREATE TABLE menu_servido (
    codigo            VARCHAR(8)   NOT NULL,
    cantidad_tiempos  INT          NOT NULL,
    tipo_menu         VARCHAR(20)  COLLATE utf8mb4_bin NOT NULL,
    CONSTRAINT pk_menu_servido PRIMARY KEY (codigo),
    CONSTRAINT fk_menu_servido_servicio FOREIGN KEY (codigo) REFERENCES servicio (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_menu_servido_tiempos CHECK (cantidad_tiempos BETWEEN 2 AND 5),
    CONSTRAINT ck_menu_servido_tipo_menu CHECK (tipo_menu IN ('Tradicional', 'Vegetariano', 'Gourmet'))
);

-- -------------------------- DATOS DE PRUEBA -------------------------

-- Clientes: primero la fila del padre y después la de su hija
INSERT INTO cliente (rut, telefono, correo) VALUES ('12345678-5', '912345678', 'camila.rojas@correo.cl');
INSERT INTO cliente_persona (rut, nombre, apellido) VALUES ('12345678-5', 'Camila', 'Rojas');

INSERT INTO cliente (rut, telefono, correo) VALUES ('15678234-3', '987654321', 'tomas.herrera@correo.cl');
INSERT INTO cliente_persona (rut, nombre, apellido) VALUES ('15678234-3', 'Tomás', 'Herrera');

INSERT INTO cliente (rut, telefono, correo) VALUES ('76123456-0', '322456789', 'contacto@eventosandes.cl');
INSERT INTO cliente_empresa (rut, razon_social, nombre_contacto) VALUES ('76123456-0', 'Eventos Andes SpA', 'Valentina Soto');

-- Servicios: primero la fila del padre y después la de su hija
INSERT INTO servicio (codigo, fecha_evento, cantidad_invitados, comuna, estado, rut_cliente)
VALUES ('COC-0001', '2027-01-15', 50, 'Viña del Mar', 'Cotizado', '12345678-5');
INSERT INTO coctel (codigo, bocados_por_persona, tipo_bocado) VALUES ('COC-0001', 10, 'Tapaditos');

INSERT INTO servicio (codigo, fecha_evento, cantidad_invitados, comuna, estado, rut_cliente)
VALUES ('BUF-0001', '2027-02-20', 50, 'Concón', 'Confirmado', '76123456-0');
INSERT INTO buffet (codigo, cantidad_estaciones, incluye_postres) VALUES ('BUF-0001', 3, TRUE);

INSERT INTO servicio (codigo, fecha_evento, cantidad_invitados, comuna, estado, rut_cliente)
VALUES ('MEN-0001', '2027-03-10', 50, 'Valparaíso', 'En preparacion', '15678234-3');
INSERT INTO menu_servido (codigo, cantidad_tiempos, tipo_menu) VALUES ('MEN-0001', 3, 'Tradicional');

INSERT INTO servicio (codigo, fecha_evento, cantidad_invitados, comuna, estado, rut_cliente)
VALUES ('COC-0002', '2027-04-05', 120, 'Quilpué', 'Cotizado', '76123456-0');
INSERT INTO coctel (codigo, bocados_por_persona, tipo_bocado) VALUES ('COC-0002', 12, 'Minis');

INSERT INTO servicio (codigo, fecha_evento, cantidad_invitados, comuna, estado, rut_cliente)
VALUES ('MEN-0002', '2026-11-20', 80, 'Limache', 'Realizado', '12345678-5');
INSERT INTO menu_servido (codigo, cantidad_tiempos, tipo_menu) VALUES ('MEN-0002', 4, 'Gourmet');
