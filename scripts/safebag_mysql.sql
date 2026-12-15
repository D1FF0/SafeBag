DROP DATABASE IF EXISTS safebag;
CREATE DATABASE safebag CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE safebag;

CREATE TABLE tipo_equipaje (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_tipo_equipaje PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_equipaje_descripcion UNIQUE (descripcion)
);

CREATE TABLE cliente (
    identificador  VARCHAR(20)   NOT NULL,
    nombre         VARCHAR(100)  NOT NULL,
    telefono       CHAR(9)       NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (identificador)
);

CREATE TABLE equipaje (
    codigo          CHAR(7)       NOT NULL,
    id_tipo         INT           NOT NULL,
    id_cliente      VARCHAR(20)   NOT NULL,
    descripcion     VARCHAR(100)  NOT NULL,
    peso            DECIMAL(5,2)  NOT NULL,
    horas_custodia  INT           NOT NULL,
    estado          VARCHAR(20)   NOT NULL DEFAULT 'Recibido',
    tiene_candado   BOOLEAN       NULL,
    compartimentos  INT           NULL,
    tamano          VARCHAR(10)   NULL,
    tiene_ruedas    BOOLEAN       NULL,
    categoria       VARCHAR(30)   NULL,
    es_fragil       BOOLEAN       NULL,
    CONSTRAINT pk_equipaje PRIMARY KEY (codigo),
    CONSTRAINT fk_equipaje_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_equipaje (id_tipo),
    CONSTRAINT fk_equipaje_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (identificador),
    CONSTRAINT ck_equipaje_peso CHECK (peso BETWEEN 0.5 AND 50.0),
    CONSTRAINT ck_equipaje_horas CHECK (horas_custodia BETWEEN 1 AND 720),
    CONSTRAINT ck_equipaje_estado CHECK (estado IN ('Recibido', 'En custodia', 'Listo para retiro', 'Retirado')),
    CONSTRAINT ck_equipaje_compartimentos CHECK (compartimentos BETWEEN 1 AND 10)
);

-- Catálogo base de tipos de equipaje
INSERT INTO tipo_equipaje (id_tipo, descripcion) VALUES (1, 'Mochila');
INSERT INTO tipo_equipaje (id_tipo, descripcion) VALUES (2, 'Maleta');
INSERT INTO tipo_equipaje (id_tipo, descripcion) VALUES (3, 'Especial');

-- Clientes precargados
INSERT INTO cliente (identificador, nombre, telefono) VALUES
    ('21456789-3', 'Diego',    '987654321'),
    ('19876543-2', 'Juanita',  '912345678'),
    ('18234567-8', 'Fernando', '956781234'),
    ('20345678-9', 'Roberto',  '945678123');

INSERT INTO equipaje (codigo, id_tipo, id_cliente, descripcion, peso, horas_custodia, estado,
                      tiene_candado, compartimentos, tamano, tiene_ruedas, categoria, es_fragil)
VALUES
    ('BAG-002',1,'21456789-3','Mochila negra',5.50,3,'En custodia',
     FALSE,3,NULL,NULL,NULL,NULL),

    ('BAG-003',2,'21456789-3','Maleta roja',16.00,3,'Recibido',
     NULL,NULL,'Grande',TRUE, NULL,NULL),

    ('BAG-012',3, '19876543-2','Metalofono',7.20,7,'Listo para retiro',
     NULL,NULL,NULL,NULL, 'Instrumento Musical', TRUE),

    ('BAG-017',2,'18234567-8','Maleta dorada',19.50,14,'Retirado',
     NULL,NULL,'Grande',TRUE, NULL, NULL),

    ('BAG-034',3,'20345678-9','Rojo con negro',12.00,8,'Recibido',
     NULL,NULL,NULL,NULL,'Equipo Deportivo',FALSE);