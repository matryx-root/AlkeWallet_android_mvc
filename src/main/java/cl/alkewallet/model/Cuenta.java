package cl.alkewallet.model;

import java.math.BigDecimal;

public class Cuenta {
    private final int id;
    private final int usuarioId;
    private BigDecimal saldo;
    private final String moneda;

    public Cuenta(int id, int usuarioId, BigDecimal saldo, String moneda) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.saldo = saldo;
        this.moneda = moneda;
    }

    public int getId() {
        return id;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public String getMoneda() {
        return moneda;
    }
}
