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

INSERT INTO tipo_equipaje (id_tipo, descripcion) VALUES (1, 'Mochila');
INSERT INTO tipo_equipaje (id_tipo, descripcion) VALUES (2, 'Maleta');
INSERT INTO tipo_equipaje (id_tipo, descripcion) VALUES (3, 'Especial');