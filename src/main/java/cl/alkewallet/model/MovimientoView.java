package cl.alkewallet.model;

public class MovimientoView {
    private final String titulo;
    private final String detalle;
    private final String monto;
    private final String fecha;
    private final String cssClass;

    public MovimientoView(String titulo, String detalle, String monto, String fecha, String cssClass) {
        this.titulo = titulo;
        this.detalle = detalle;
        this.monto = monto;
        this.fecha = fecha;
        this.cssClass = cssClass;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDetalle() {
        return detalle;
    }

    public String getMonto() {
        return monto;
    }

    public String getFecha() {
        return fecha;
    }

    public String getCssClass() {
        return cssClass;
    }
}
