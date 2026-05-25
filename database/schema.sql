CREATE DATABASE IF NOT EXISTS `WalletRepository`
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'wallet_app'@'localhost' IDENTIFIED BY 'wallet_app_2026';
ALTER USER 'wallet_app'@'localhost' IDENTIFIED BY 'wallet_app_2026';

CREATE USER IF NOT EXISTS 'wallet_app'@'127.0.0.1' IDENTIFIED BY 'wallet_app_2026';
ALTER USER 'wallet_app'@'127.0.0.1' IDENTIFIED BY 'wallet_app_2026';

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
ON `WalletRepository`.*
TO 'wallet_app'@'localhost';

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
ON `WalletRepository`.*
TO 'wallet_app'@'127.0.0.1';

FLUSH PRIVILEGES;

USE `WalletRepository`;

CREATE TABLE IF NOT EXISTS usuario (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    apellido VARCHAR(80) NOT NULL,
    correo_electronico VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(128) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS cuenta (
    cuenta_id INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NOT NULL UNIQUE,
    saldo DECIMAL(15, 0) NOT NULL DEFAULT 0,
    moneda CHAR(3) NOT NULL DEFAULT 'CLP',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_cuenta_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuario(user_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_cuenta_saldo_no_negativo CHECK (saldo >= 0)
);

CREATE TABLE IF NOT EXISTS transaccion (
    transaccion_id INT AUTO_INCREMENT PRIMARY KEY,
    cuenta_id INT NOT NULL,
    tipo ENUM('DEPOSITO', 'RETIRO') NOT NULL,
    monto DECIMAL(15, 0) NOT NULL,
    descripcion VARCHAR(180) NOT NULL,
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transaccion_cuenta
        FOREIGN KEY (cuenta_id) REFERENCES cuenta(cuenta_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_transaccion_monto_positivo CHECK (monto > 0)
);

INSERT INTO usuario (nombre, apellido, correo_electronico, password_hash)
SELECT 'Valentina', 'Alvarez', 'valentina@alke.cl',
       '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92'
WHERE NOT EXISTS (
    SELECT 1 FROM usuario WHERE correo_electronico = 'valentina@alke.cl'
);

INSERT INTO usuario (nombre, apellido, correo_electronico, password_hash)
SELECT 'Javier', 'Perez', 'javier@alke.cl',
       '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92'
WHERE NOT EXISTS (
    SELECT 1 FROM usuario WHERE correo_electronico = 'javier@alke.cl'
);

INSERT INTO usuario (nombre, apellido, correo_electronico, password_hash)
SELECT 'Antonio', 'Banderas', 'antonio@alke.cl',
       '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92'
WHERE NOT EXISTS (
    SELECT 1 FROM usuario WHERE correo_electronico = 'antonio@alke.cl'
);

INSERT INTO cuenta (usuario_id, saldo, moneda)
SELECT user_id, 250000, 'CLP'
FROM usuario
WHERE correo_electronico = 'valentina@alke.cl'
  AND NOT EXISTS (
      SELECT 1 FROM cuenta WHERE cuenta.usuario_id = usuario.user_id
  );

INSERT INTO cuenta (usuario_id, saldo, moneda)
SELECT user_id, 175000, 'CLP'
FROM usuario
WHERE correo_electronico = 'javier@alke.cl'
  AND NOT EXISTS (
      SELECT 1 FROM cuenta WHERE cuenta.usuario_id = usuario.user_id
  );

INSERT INTO cuenta (usuario_id, saldo, moneda)
SELECT user_id, 99000, 'CLP'
FROM usuario
WHERE correo_electronico = 'antonio@alke.cl'
  AND NOT EXISTS (
      SELECT 1 FROM cuenta WHERE cuenta.usuario_id = usuario.user_id
  );

INSERT INTO transaccion (cuenta_id, tipo, monto, descripcion)
SELECT cuenta_id, 'DEPOSITO', saldo, 'Saldo inicial'
FROM cuenta
WHERE NOT EXISTS (
    SELECT 1
    FROM transaccion
    WHERE transaccion.cuenta_id = cuenta.cuenta_id
      AND transaccion.descripcion = 'Saldo inicial'
);
