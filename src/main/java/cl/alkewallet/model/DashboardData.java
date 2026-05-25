package cl.alkewallet.model;

import java.util.List;

public class DashboardData {
    private final Usuario usuario;
    private final String saldoDisponible;
    private final List<MovimientoView> movimientos;

    public DashboardData(Usuario usuario, String saldoDisponible, List<MovimientoView> movimientos) {
        this.usuario = usuario;
        this.saldoDisponible = saldoDisponible;
        this.movimientos = movimientos;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getSaldoDisponible() {
        return saldoDisponible;
    }

    public List<MovimientoView> getMovimientos() {
        return movimientos;
    }
}
