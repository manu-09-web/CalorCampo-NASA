package calorcampo.modelo;

import java.time.LocalDate;

/**
 * Indice de riesgo agroclimatico de un municipio en los ultimos 14 dias.
 * Se ordena en la Cola con Prioridad: el de MAYOR indice sale primero.
 */
public class RiesgoMunicipio {

    private final String municipio;
    private final String region;
    private final String cultivo;
    private final LocalDate fecha;
    private final double indice;        // 0 a 100
    private final int diasSecos;
    private final int diasCalurosos;
    private final double lluvia14;
    private final double lluviaNormal14;

    public RiesgoMunicipio(String municipio, String region, String cultivo, LocalDate fecha,
                           double indice, int diasSecos, int diasCalurosos,
                           double lluvia14, double lluviaNormal14) {
        this.municipio = municipio;
        this.region = region;
        this.cultivo = cultivo;
        this.fecha = fecha;
        this.indice = indice;
        this.diasSecos = diasSecos;
        this.diasCalurosos = diasCalurosos;
        this.lluvia14 = lluvia14;
        this.lluviaNormal14 = lluviaNormal14;
    }

    public String nivel() {
        if (indice >= 60) return "ALTO";
        if (indice >= 35) return "MEDIO";
        return "BAJO";
    }

    public String getMunicipio() { return municipio; }
    public String getRegion() { return region; }
    public String getCultivo() { return cultivo; }
    public LocalDate getFecha() { return fecha; }
    public double getIndice() { return indice; }
    public int getDiasSecos() { return diasSecos; }
    public int getDiasCalurosos() { return diasCalurosos; }
    public double getLluvia14() { return lluvia14; }
    public double getLluviaNormal14() { return lluviaNormal14; }

    @Override
    public String toString() {
        return String.format("%-26s %-20s %-5s %6.1f  %-5s  secos:%2d  calor:%2d  lluvia14: %6.1f mm (normal %5.1f)",
                municipio, region, cultivo, indice, nivel(), diasSecos, diasCalurosos, lluvia14, lluviaNormal14);
    }
}
