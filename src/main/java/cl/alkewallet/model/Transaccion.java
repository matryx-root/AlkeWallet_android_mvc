package cl.alkewallet.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaccion {
    private final int id;
    private final int cuentaId;
    private final TipoTransaccion tipo;
    private final BigDecimal monto;
    private final String descripcion;
    private final LocalDateTime fecha;

    public Transaccion(int id, int cuentaId, TipoTransaccion tipo, BigDecimal monto, String descripcion, LocalDateTime fecha) {
        this.id = id;
        this.cuentaId = cuentaId;
        this.tipo = tipo;
        this.monto = monto;
        this.descripcion = descripcion;
        this.fecha = fecha;
    }

    public int getId() {
        return id;
    }

    public int getCuentaId() {
        return cuentaId;
    }

    public TipoTransaccion getTipo() {
        return tipo;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}
