package calorcampo.modelo;

import java.time.LocalDate;

/** Alerta agroclimatica generada al analizar los datos (se guarda en la Pila). */
public class Alerta {

    private final LocalDate fecha;
    private final String municipio;
    private final String tipo;     // OLA DE CALOR, RACHA SECA, LLUVIA INTENSA, MANUAL
    private final String nivel;    // BAJO, MEDIO, ALTO
    private final String detalle;

    public Alerta(LocalDate fecha, String municipio, String tipo, String nivel, String detalle) {
        this.fecha = fecha;
        this.municipio = municipio;
        this.tipo = tipo;
        this.nivel = nivel;
        this.detalle = detalle;
    }

    public LocalDate getFecha() { return fecha; }
    public String getMunicipio() { return municipio; }
    public String getTipo() { return tipo; }
    public String getNivel() { return nivel; }
    public String getDetalle() { return detalle; }

    @Override
    public String toString() {
        return String.format("[%s] %-6s %-15s %-26s %s", fecha, nivel, tipo, municipio, detalle);
    }
}
