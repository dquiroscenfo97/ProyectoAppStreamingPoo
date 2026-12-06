-- Creación de la base de datos
CREATE DATABASE bdStreaming;
-- Activación de la base de datos
USE bdStreaming;

-- Tabla de Administradores
CREATE TABLE administradores(
    ID INT PRIMARY KEY AUTO_INCREMENT,
    correoElectronico VARCHAR(100) NOT NULL UNIQUE,
    nombreUsuario VARCHAR(50) NOT NULL UNIQUE,
    contrasenia VARCHAR(100) NOT NULL
);

-- Tabla de Usuarios
CREATE TABLE usuarios(
    ID INT PRIMARY KEY AUTO_INCREMENT,
    correoElectronico VARCHAR(100) NOT NULL UNIQUE,
    nombreUsuario VARCHAR(50) NOT NULL UNIQUE,
    contrasenia VARCHAR(100) NOT NULL,
    nombreCompleto VARCHAR(100) NOT NULL,
    fechaNacimiento DATE NOT NULL,
    nacionalidad VARCHAR(50) NOT NULL,
    cedula VARCHAR(20) NOT NULL,
    avatar VARCHAR(255),
    saldo DOUBLE NOT NULL DEFAULT 4.99
);

-- Tabla de Canciones
CREATE TABLE canciones(
    ID INT PRIMARY KEY AUTO_INCREMENT,
    titulo VARCHAR(100) NOT NULL,
    genero VARCHAR(50) NOT NULL,
    artista VARCHAR(100) NOT NULL,
    compositor VARCHAR(100) NOT NULL,
    fechaLanzamiento DATE NOT NULL,
    album VARCHAR(100),
    caratula VARCHAR(255),
    calificacion DOUBLE DEFAULT 0.0,
    precio DOUBLE NOT NULL,
    vecesComprada INT DEFAULT 0,
    cantidadCalificaciones INT DEFAULT 0,
    rutaArchivoAudio VARCHAR(300) NOT NULL
);

-- Tabla de Listas de Reproducción
CREATE TABLE listas_reproduccion(
    ID INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    fechaCreacion DATE NOT NULL,
    calificacion DOUBLE DEFAULT 0.0,
    usuarioID INT NOT NULL,
    FOREIGN KEY (usuarioID) REFERENCES usuarios(ID)
);

-- Tabla intermedia: Colección de canciones compradas por un usuario
CREATE TABLE colecciones_usuario(
    usuarioID INT NOT NULL,
    cancionID INT NOT NULL,
    PRIMARY KEY (usuarioID, cancionID),
    FOREIGN KEY (usuarioID) REFERENCES usuarios(ID),
    FOREIGN KEY (cancionID) REFERENCES canciones(ID)
);

-- Tabla intermedia: Canciones dentro de una lista de reproducción
CREATE TABLE canciones_listas(
    listaID INT NOT NULL,
    cancionID INT NOT NULL,
    PRIMARY KEY (listaID, cancionID),
    FOREIGN KEY (listaID) REFERENCES listas_reproduccion(ID),
    FOREIGN KEY (cancionID) REFERENCES canciones(ID)
);