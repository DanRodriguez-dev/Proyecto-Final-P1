
IF DB_ID(N'AlquilerVehiculos') IS NULL
	CREATE DATABASE AlquilerVehiculos;
GO

USE AlquilerVehiculos;
GO

/* ---------- Solo si se quiere reiniciar todo (BORRA LOS DATOS) ----------
DROP TABLE IF EXISTS alquileres;
DROP TABLE IF EXISTS autos;
DROP TABLE IF EXISTS motos;
DROP TABLE IF EXISTS camionetas;
DROP TABLE IF EXISTS vehiculos;
DROP TABLE IF EXISTS clientes;
GO
------------------------------------------------------------------------ */

CREATE TABLE clientes(
	cedula CHAR(11) NOT NULL,
	nombres NVARCHAR(60) NOT NULL,
	apellidos NVARCHAR(100) NOT NULL,
	correo VARCHAR(254) NOT NULL,
	numero_telefonico CHAR(10) NOT NULL,
	numero_licencia CHAR(11) NOT NULL,
	vencimiento_licencia DATE NOT NULL
);

ALTER TABLE clientes ADD CONSTRAINT PK_clientes PRIMARY KEY(cedula);
ALTER TABLE clientes ADD CONSTRAINT CK_clientes_cedula CHECK (cedula NOT LIKE '%[^0-9]%');
ALTER TABLE clientes ADD CONSTRAINT CK_clientes_telefono CHECK (numero_telefonico NOT LIKE '%[^0-9]%');
ALTER TABLE clientes ADD CONSTRAINT CK_clientes_licencia CHECK (numero_licencia = cedula);
GO

CREATE TABLE vehiculos(
	matricula CHAR(7) NOT NULL,
	marca NVARCHAR(50) NOT NULL,
	modelo NVARCHAR(50) NOT NULL,
	anio_lanzamiento SMALLINT NOT NULL,
	kilometraje DECIMAL(10,1) NOT NULL,
	valoracion_mercado DECIMAL(12,2) NOT NULL,
	estado VARCHAR(20) NOT NULL,
	transmision VARCHAR(10) NOT NULL,
	tipo VARCHAR(10) NOT NULL
);

ALTER TABLE vehiculos ADD CONSTRAINT PK_vehiculos PRIMARY KEY(matricula);
ALTER TABLE vehiculos ADD CONSTRAINT UQ_vehiculos_matricula_tipo UNIQUE(matricula, tipo);

CREATE TABLE autos(
	matricula CHAR(7) NOT NULL,
	tipo VARCHAR(10) NOT NULL,
	cantidad_puertas TINYINT NOT NULL
);

ALTER TABLE autos ADD CONSTRAINT PK_autos PRIMARY KEY(matricula);
ALTER TABLE autos ADD CONSTRAINT DF_autos_tipo DEFAULT 'AUTO' FOR tipo;
ALTER TABLE autos ADD CONSTRAINT CK_autos_tipo CHECK (tipo = 'AUTO');
ALTER TABLE autos ADD CONSTRAINT CK_autos_puertas CHECK (cantidad_puertas > 0);
ALTER TABLE autos ADD CONSTRAINT FK_autos_vehiculos FOREIGN KEY(matricula, tipo)
	REFERENCES vehiculos(matricula, tipo) ON DELETE CASCADE;
GO

CREATE TABLE motos(
	matricula CHAR(7) NOT NULL,
	tipo VARCHAR(10) NOT NULL,
	cilindrada INT NOT NULL
);

ALTER TABLE motos ADD CONSTRAINT PK_motos PRIMARY KEY(matricula);
ALTER TABLE motos ADD CONSTRAINT DF_motos_tipo DEFAULT 'MOTO' FOR tipo;
ALTER TABLE motos ADD CONSTRAINT CK_motos_tipo CHECK (tipo = 'MOTO');
ALTER TABLE motos ADD CONSTRAINT CK_motos_cilindrada CHECK (cilindrada > 0);
ALTER TABLE motos ADD CONSTRAINT FK_motos_vehiculos FOREIGN KEY(matricula, tipo)
	REFERENCES vehiculos(matricula, tipo) ON DELETE CASCADE;
GO

CREATE TABLE camionetas(
	matricula CHAR(7) NOT NULL,
	tipo VARCHAR(10) NOT NULL,
	capacidad_carga DECIMAL(10,2) NOT NULL
);

ALTER TABLE camionetas ADD CONSTRAINT PK_camionetas PRIMARY KEY(matricula);
ALTER TABLE camionetas ADD CONSTRAINT DF_camionetas_tipo DEFAULT 'CAMIONETA' FOR tipo;
ALTER TABLE camionetas ADD CONSTRAINT CK_camionetas_tipo CHECK (tipo = 'CAMIONETA');
ALTER TABLE camionetas ADD CONSTRAINT CK_camionetas_capacidad CHECK (capacidad_carga > 0);
ALTER TABLE camionetas ADD CONSTRAINT FK_camionetas_vehiculos FOREIGN KEY(matricula, tipo)
	REFERENCES vehiculos(matricula, tipo) ON DELETE CASCADE;
GO



CREATE TABLE alquileres(
	id_alquiler INT IDENTITY(1,1) NOT NULL,
	cedula_cliente CHAR(11) NOT NULL,
	matricula_vehiculo CHAR(7) NOT NULL,
	fecha_inicio DATE NOT NULL,
	fecha_devolucion_prevista DATE NOT NULL,
	fecha_devolucion DATE NULL,
	estado VARCHAR(10) NOT NULL,
	valoracion_aplicada DECIMAL(12,2) NOT NULL,
	tarifa_diaria_aplicada DECIMAL(12,2) NOT NULL,
	seguro_diario_aplicado DECIMAL(12,2) NOT NULL,
	porcentaje_itbis_aplicado DECIMAL(5,4) NOT NULL,
	porcentaje_descuento_aplicado DECIMAL(5,4) NOT NULL,
	factor_penalidad_aplicado DECIMAL(5,2) NOT NULL,
	monto_penalidad DECIMAL(12,2) NOT NULL,
	total DECIMAL(14,2) NOT NULL
);

ALTER TABLE alquileres ADD CONSTRAINT PK_alquileres PRIMARY KEY(id_alquiler);
ALTER TABLE alquileres ADD CONSTRAINT DF_alquileres_penalidad DEFAULT 0 FOR monto_penalidad;
ALTER TABLE alquileres ADD CONSTRAINT FK_alquileres_clientes FOREIGN KEY(cedula_cliente) REFERENCES clientes(cedula);
ALTER TABLE alquileres ADD CONSTRAINT FK_alquileres_vehiculos FOREIGN KEY(matricula_vehiculo) REFERENCES vehiculos(matricula);
GO
