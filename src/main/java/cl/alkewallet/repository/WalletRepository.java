package cl.alkewallet.repository;

import cl.alkewallet.config.DatabaseConfig;
import cl.alkewallet.model.Cuenta;
import cl.alkewallet.model.TipoTransaccion;
import cl.alkewallet.model.Transaccion;
import cl.alkewallet.model.Usuario;
import cl.alkewallet.service.PasswordUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class WalletRepository {
    private static final String MYSQL_DRIVER = "com.mysql.cj.jdbc.Driver";
    private final String url;
    private final String username;
    private final String password;

    public WalletRepository() {
        this(DatabaseConfig.url(), DatabaseConfig.username(), DatabaseConfig.password());
    }

    public WalletRepository(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
        inicializarBaseDeDatos();
    }

    private Connection getConnection() throws SQLException {
        loadDriver();
        return DriverManager.getConnection(url, username, password);
    }

    private void loadDriver() {
        try {
            Class.forName(MYSQL_DRIVER);
        } catch (ClassNotFoundException error) {
            throw new IllegalStateException("No se encontro el driver JDBC de MySQL.", error);
        }
    }

    public Optional<Usuario> buscarUsuarioPorCorreo(String correo) {
        if (correo == null) {
            return Optional.empty();
        }
        String sql = """
                SELECT user_id, nombre, apellido, correo_electronico, password_hash
                FROM usuario
                WHERE correo_electronico = ?
                """;
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, correo.trim().toLowerCase());
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapUsuario(resultSet)) : Optional.empty();
            }
        } catch (SQLException error) {
            throw new IllegalStateException("No se pudo buscar el usuario por correo.", error);
        }
    }

    public Optional<Usuario> buscarUsuarioPorId(int id) {
        String sql = """
                SELECT user_id, nombre, apellido, correo_electronico, password_hash
                FROM usuario
                WHERE user_id = ?
                """;
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapUsuario(resultSet)) : Optional.empty();
            }
        } catch (SQLException error) {
            throw new IllegalStateException("No se pudo buscar el usuario por id.", error);
        }
    }

    public Optional<Cuenta> buscarCuentaPorUsuarioId(int usuarioId) {
        String sql = """
                SELECT cuenta_id, usuario_id, saldo, moneda
                FROM cuenta
                WHERE usuario_id = ?
                """;
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, usuarioId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapCuenta(resultSet)) : Optional.empty();
            }
        } catch (SQLException error) {
            throw new IllegalStateException("No se pudo buscar la cuenta del usuario.", error);
        }
    }

    public synchronized void actualizarSaldo(int usuarioId, BigDecimal nuevoSaldo) {
        String sql = "UPDATE cuenta SET saldo = ? WHERE usuario_id = ?";
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, nuevoSaldo);
            statement.setInt(2, usuarioId);
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("La cuenta no existe.");
            }
        } catch (SQLException error) {
            throw new IllegalStateException("No se pudo actualizar el saldo.", error);
        }
    }

    public synchronized Transaccion registrarTransaccion(int cuentaId, TipoTransaccion tipo, BigDecimal monto, String descripcion) {
        String sql = """
                INSERT INTO transaccion (cuenta_id, tipo, monto, descripcion)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection connection = getConnection()) {
            return insertarTransaccion(connection, cuentaId, tipo, monto, descripcion);
        } catch (SQLException error) {
            throw new IllegalStateException("No se pudo registrar la transaccion.", error);
        }
    }

    public synchronized void depositar(int usuarioId, BigDecimal monto, String descripcion) {
        ejecutarMovimiento(usuarioId, monto, descripcion, TipoTransaccion.DEPOSITO);
    }

    public synchronized void retirar(int usuarioId, BigDecimal monto, String descripcion) {
        ejecutarMovimiento(usuarioId, monto, descripcion, TipoTransaccion.RETIRO);
    }

    private void ejecutarMovimiento(int usuarioId, BigDecimal monto, String descripcion, TipoTransaccion tipo) {
        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                Cuenta cuenta = buscarCuentaBloqueada(connection, usuarioId)
                        .orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada."));
                BigDecimal nuevoSaldo = tipo == TipoTransaccion.DEPOSITO
                        ? cuenta.getSaldo().add(monto)
                        : cuenta.getSaldo().subtract(monto);
                if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
                    throw new IllegalArgumentException("Saldo insuficiente para realizar el retiro.");
                }
                actualizarSaldo(connection, cuenta.getId(), nuevoSaldo);
                insertarTransaccion(connection, cuenta.getId(), tipo, monto, descripcion);
                connection.commit();
            } catch (RuntimeException | SQLException error) {
                connection.rollback();
                throw error;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException error) {
            throw new IllegalStateException("No se pudo ejecutar el movimiento.", error);
        }
    }

    public List<Transaccion> listarTransacciones(int cuentaId) {
        String sql = """
                SELECT transaccion_id, cuenta_id, tipo, monto, descripcion, fecha
                FROM transaccion
                WHERE cuenta_id = ?
                ORDER BY fecha DESC, transaccion_id DESC
                """;
        List<Transaccion> transacciones = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, cuentaId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    transacciones.add(mapTransaccion(resultSet));
                }
            }
            return transacciones;
        } catch (SQLException error) {
            throw new IllegalStateException("No se pudo listar el historial de transacciones.", error);
        }
    }

    public synchronized void reiniciarDatosDemo() {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM transaccion");
            statement.executeUpdate("DELETE FROM cuenta");
            statement.executeUpdate("DELETE FROM usuario");
            statement.executeUpdate("ALTER TABLE transaccion AUTO_INCREMENT = 1");
            statement.executeUpdate("ALTER TABLE cuenta AUTO_INCREMENT = 1");
            statement.executeUpdate("ALTER TABLE usuario AUTO_INCREMENT = 1");
            seed(connection);
        } catch (SQLException error) {
            throw new IllegalStateException("No se pudieron reiniciar los datos demo.", error);
        }
    }

    private void inicializarBaseDeDatos() {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS usuario (
                        user_id INT AUTO_INCREMENT PRIMARY KEY,
                        nombre VARCHAR(80) NOT NULL,
                        apellido VARCHAR(80) NOT NULL,
                        correo_electronico VARCHAR(150) NOT NULL UNIQUE,
                        password_hash VARCHAR(128) NOT NULL,
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
                    )
                    """);
            statement.executeUpdate("""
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
                    )
                    """);
            statement.executeUpdate("""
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
                    )
                    """);
            if (contarUsuarios(connection) == 0) {
                seed(connection);
            }
        } catch (SQLException error) {
            throw new IllegalStateException("No se pudo inicializar la base de datos WalletRepository.", error);
        }
    }

    private int contarUsuarios(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM usuario")) {
            resultSet.next();
            return resultSet.getInt(1);
        }
    }

    private void seed(Connection connection) throws SQLException {
        agregarUsuario(connection, "Valentina", "Alvarez", "valentina@alke.cl", new BigDecimal("250000"));
        agregarUsuario(connection, "Javier", "Perez", "javier@alke.cl", new BigDecimal("175000"));
        agregarUsuario(connection, "Antonio", "Banderas", "antonio@alke.cl", new BigDecimal("99000"));
    }

    private void agregarUsuario(Connection connection, String nombre, String apellido, String correo, BigDecimal saldoInicial)
            throws SQLException {
        int usuarioId;
        try (PreparedStatement usuarioStatement = connection.prepareStatement("""
                INSERT INTO usuario (nombre, apellido, correo_electronico, password_hash)
                VALUES (?, ?, ?, ?)
                """, Statement.RETURN_GENERATED_KEYS)) {
            usuarioStatement.setString(1, nombre);
            usuarioStatement.setString(2, apellido);
            usuarioStatement.setString(3, correo);
            usuarioStatement.setString(4, PasswordUtil.hash("123456"));
            usuarioStatement.executeUpdate();
            try (ResultSet keys = usuarioStatement.getGeneratedKeys()) {
                keys.next();
                usuarioId = keys.getInt(1);
            }
        }

        int cuentaId;
        try (PreparedStatement cuentaStatement = connection.prepareStatement("""
                INSERT INTO cuenta (usuario_id, saldo, moneda)
                VALUES (?, ?, 'CLP')
                """, Statement.RETURN_GENERATED_KEYS)) {
            cuentaStatement.setInt(1, usuarioId);
            cuentaStatement.setBigDecimal(2, saldoInicial);
            cuentaStatement.executeUpdate();
            try (ResultSet keys = cuentaStatement.getGeneratedKeys()) {
                keys.next();
                cuentaId = keys.getInt(1);
            }
        }
        insertarTransaccion(connection, cuentaId, TipoTransaccion.DEPOSITO, saldoInicial, "Saldo inicial");
    }

    private Optional<Cuenta> buscarCuentaBloqueada(Connection connection, int usuarioId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                SELECT cuenta_id, usuario_id, saldo, moneda
                FROM cuenta
                WHERE usuario_id = ?
                FOR UPDATE
                """)) {
            statement.setInt(1, usuarioId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapCuenta(resultSet)) : Optional.empty();
            }
        }
    }

    private void actualizarSaldo(Connection connection, int cuentaId, BigDecimal nuevoSaldo) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("UPDATE cuenta SET saldo = ? WHERE cuenta_id = ?")) {
            statement.setBigDecimal(1, nuevoSaldo);
            statement.setInt(2, cuentaId);
            statement.executeUpdate();
        }
    }

    private Transaccion insertarTransaccion(Connection connection, int cuentaId, TipoTransaccion tipo, BigDecimal monto, String descripcion)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                INSERT INTO transaccion (cuenta_id, tipo, monto, descripcion)
                VALUES (?, ?, ?, ?)
                """, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, cuentaId);
            statement.setString(2, tipo.name());
            statement.setBigDecimal(3, monto);
            statement.setString(4, descripcion);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                int transaccionId = keys.getInt(1);
                return new Transaccion(transaccionId, cuentaId, tipo, monto, descripcion, LocalDateTime.now());
            }
        }
    }

    private Usuario mapUsuario(ResultSet resultSet) throws SQLException {
        return new Usuario(
                resultSet.getInt("user_id"),
                resultSet.getString("nombre"),
                resultSet.getString("apellido"),
                resultSet.getString("correo_electronico"),
                resultSet.getString("password_hash")
        );
    }

    private Cuenta mapCuenta(ResultSet resultSet) throws SQLException {
        return new Cuenta(
                resultSet.getInt("cuenta_id"),
                resultSet.getInt("usuario_id"),
                resultSet.getBigDecimal("saldo"),
                resultSet.getString("moneda")
        );
    }

    private Transaccion mapTransaccion(ResultSet resultSet) throws SQLException {
        Timestamp fecha = resultSet.getTimestamp("fecha");
        return new Transaccion(
                resultSet.getInt("transaccion_id"),
                resultSet.getInt("cuenta_id"),
                TipoTransaccion.valueOf(resultSet.getString("tipo")),
                resultSet.getBigDecimal("monto"),
                resultSet.getString("descripcion"),
                fecha.toLocalDateTime()
        );
    }
}
