package cl.alkewallet.service;

import cl.alkewallet.model.Cuenta;
import cl.alkewallet.model.DashboardData;
import cl.alkewallet.model.MovimientoView;
import cl.alkewallet.model.TipoTransaccion;
import cl.alkewallet.model.Transaccion;
import cl.alkewallet.model.Usuario;
import cl.alkewallet.repository.WalletRepository;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class WalletService {
    private static final WalletService INSTANCE = new WalletService(new WalletRepository());
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final WalletRepository repository;

    public WalletService(WalletRepository repository) {
        this.repository = repository;
    }

    public static WalletService getInstance() {
        return INSTANCE;
    }

    public Optional<Usuario> autenticar(String correo, String password) {
        if (correo == null || password == null || correo.isBlank() || password.isBlank()) {
            return Optional.empty();
        }
        return repository.buscarUsuarioPorCorreo(correo)
                .filter(usuario -> PasswordUtil.matches(password, usuario.getPasswordHash()));
    }

    public DashboardData obtenerDashboard(int usuarioId) {
        Usuario usuario = repository.buscarUsuarioPorId(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));
        Cuenta cuenta = obtenerCuenta(usuarioId);
        List<MovimientoView> movimientos = repository.listarTransacciones(cuenta.getId()).stream()
                .map(this::crearMovimientoView)
                .toList();
        return new DashboardData(usuario, formatearMoneda(cuenta.getSaldo()), movimientos);
    }

    public BigDecimal obtenerSaldo(int usuarioId) {
        return obtenerCuenta(usuarioId).getSaldo();
    }

    public void depositar(int usuarioId, String montoTexto) {
        BigDecimal monto = parsearMonto(montoTexto);
        obtenerCuenta(usuarioId);
        repository.depositar(usuarioId, monto, "Deposito de fondos");
    }

    public void retirar(int usuarioId, String montoTexto) {
        BigDecimal monto = parsearMonto(montoTexto);
        obtenerCuenta(usuarioId);
        repository.retirar(usuarioId, monto, "Retiro de fondos");
    }

    private Cuenta obtenerCuenta(int usuarioId) {
        return repository.buscarCuentaPorUsuarioId(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Cuenta no encontrada."));
    }

    private BigDecimal parsearMonto(String montoTexto) {
        if (montoTexto == null || montoTexto.isBlank()) {
            throw new IllegalArgumentException("Ingresa un monto.");
        }
        String limpio = montoTexto.trim();
        if (limpio.contains(",")) {
            throw new IllegalArgumentException("El monto debe ingresarse en pesos chilenos sin decimales.");
        }
        if (limpio.contains(".") && !limpio.matches("\\d{1,3}(\\.\\d{3})+")) {
            throw new IllegalArgumentException("El monto debe ingresarse en pesos chilenos sin decimales.");
        }
        String normalizado = limpio.replace(".", "");
        BigDecimal monto;
        try {
            monto = new BigDecimal(normalizado);
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("El monto debe ser numerico.");
        }
        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero.");
        }
        if (monto.scale() > 0) {
            throw new IllegalArgumentException("El monto debe ingresarse en pesos chilenos sin decimales.");
        }
        return monto;
    }

    private MovimientoView crearMovimientoView(Transaccion transaccion) {
        boolean deposito = transaccion.getTipo() == TipoTransaccion.DEPOSITO;
        String signo = deposito ? "+" : "-";
        return new MovimientoView(
                deposito ? "Deposito recibido" : "Retiro realizado",
                transaccion.getDescripcion(),
                signo + formatearMoneda(transaccion.getMonto()),
                transaccion.getFecha().format(DATE_FORMATTER),
                deposito ? "positive" : "negative"
        );
    }

    private String formatearMoneda(BigDecimal monto) {
        NumberFormat format = NumberFormat.getCurrencyInstance(LOCALE_CL);
        format.setMaximumFractionDigits(0);
        return format.format(monto);
    }
}
