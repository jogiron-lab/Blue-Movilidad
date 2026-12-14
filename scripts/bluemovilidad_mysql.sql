-- =====================================================================
-- Blue Movilidad - Sistema de Gestión de Terminal de Buses
-- Base de datos relacional normalizada (MySQL 8 / Laragon)
-- =====================================================================

DROP DATABASE IF EXISTS bluemovilidad;
CREATE DATABASE bluemovilidad CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE bluemovilidad;

-- Tabla maestra de buses y sus conductores asignados
CREATE TABLE bus (
    id_bus             INT          NOT NULL AUTO_INCREMENT,
    patente            VARCHAR(15)  NOT NULL,
    modelo             VARCHAR(60)  NOT NULL,
    capacidad_asientos INT          NOT NULL,
    nombre_conductor   VARCHAR(80)  NOT NULL,
    CONSTRAINT pk_bus PRIMARY KEY (id_bus),
    CONSTRAINT uq_bus_patente UNIQUE (patente),
    CONSTRAINT ck_bus_capacidad CHECK (capacidad_asientos > 0)
);

-- Tabla supertipo de viajes programados (colabora con bus)
CREATE TABLE viaje (
    id_viaje             INT            NOT NULL AUTO_INCREMENT,
    id_bus               INT            NOT NULL,
    tipo_viaje           VARCHAR(20)    NOT NULL,
    origen               VARCHAR(60)    NOT NULL,
    destino              VARCHAR(60)    NOT NULL,
    fecha_salida         DATE           NOT NULL,
    precio_base          DECIMAL(10, 2) NOT NULL,
    pasajeros_vendidos   INT            NOT NULL DEFAULT 0,
    CONSTRAINT pk_viaje PRIMARY KEY (id_viaje),
    CONSTRAINT fk_viaje_bus FOREIGN KEY (id_bus)
        REFERENCES bus (id_bus)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT ck_viaje_tipo CHECK (tipo_viaje IN ('Regional', 'Interurbano')),
    CONSTRAINT ck_viaje_precio CHECK (precio_base > 0),
    CONSTRAINT ck_viaje_pasajeros CHECK (pasajeros_vendidos >= 0)
);

-- Tabla subtipo: Viaje Regional (1:1 con viaje)
CREATE TABLE viaje_regional (
    id_viaje            INT     NOT NULL,
    paradas_intermedias INT     NOT NULL,
    equipaje_extra      BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_viaje_regional PRIMARY KEY (id_viaje),
    CONSTRAINT fk_regional_viaje FOREIGN KEY (id_viaje)
        REFERENCES viaje (id_viaje)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT ck_regional_paradas CHECK (paradas_intermedias >= 0)
);

-- Tabla subtipo: Viaje Interurbano (1:1 con viaje)
CREATE TABLE viaje_interurbano (
    id_viaje          INT     NOT NULL,
    kilometros        INT     NOT NULL,
    servicio_cama     BOOLEAN NOT NULL DEFAULT FALSE,
    incluye_refrigerio BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_viaje_interurbano PRIMARY KEY (id_viaje),
    CONSTRAINT fk_interurbano_viaje FOREIGN KEY (id_viaje)
        REFERENCES viaje (id_viaje)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT ck_interurbano_km CHECK (kilometros > 0)
);

-- Datos iniciales de flota para pruebas
INSERT INTO bus (patente, modelo, capacidad_asientos, nombre_conductor) VALUES
('BMLV-10', 'Mercedes-Benz O500 RS', 44, 'Carlos Mendoza'),
('BMLV-24', 'Marcopolo Paradiso G8', 48, 'Andrea Paredes');

