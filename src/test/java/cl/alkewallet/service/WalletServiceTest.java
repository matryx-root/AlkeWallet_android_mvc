package cl.alkewallet.service;

import cl.alkewallet.repository.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WalletServiceTest {
    private WalletService service;
    private WalletRepository repository;

    @BeforeEach
    void setUp() {
        repository = new WalletRepository();
        repository.reiniciarDatosDemo();
        service = new WalletService(repository);
    }

    @Test
    void autenticarAceptaUsuarioDemo() {
        assertTrue(service.autenticar("valentina@alke.cl", "123456").isPresent());
    }

    @Test
    void depositoAumentaSaldoDisponible() {
        service.depositar(1, "5000");

        assertEquals(new BigDecimal("255000"), service.obtenerSaldo(1));
    }

    @Test
    void retiroDescuentaSaldoDisponible() {
        service.retirar(1, "10000");

        assertEquals(new BigDecimal("240000"), service.obtenerSaldo(1));
    }

    @Test
    void retiroMayorAlSaldoEsRechazado() {
        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> service.retirar(3, "1000000")
        );

        assertEquals("Saldo insuficiente para realizar el retiro.", error.getMessage());
    }

    @Test
    void montoDebeSerEnteroPositivo() {
        assertThrows(IllegalArgumentException.class, () -> service.depositar(1, "0"));
        assertThrows(IllegalArgumentException.class, () -> service.depositar(1, "100.50"));
    }
}
