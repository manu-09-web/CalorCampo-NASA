package calorcampo.modelo;

import java.time.LocalDate;

/**
 * Un registro diario de clima de NASA POWER para un municipio de Chiapas.
 * Equivale a la clase "Sismo" del ejemplo del profesor: cada linea del CSV es un objeto.
 */
public class RegistroClima {

    /** Un dia se considera SECO si llovio menos de 1 mm (criterio agroclimatico comun). */
    public static final double UMBRAL_DIA_SECO_MM = 1.0;

    private final String municipio;
    private final String region;
    private final String cultivo;
    private final double latitud;
    private final double longitud;
    private final LocalDate fecha;
    private final double tempMax;        // T2M_MAX  (grados C)
    private final double tempMin;        // T2M_MIN  (grados C)
    private final double precipitacion;  // PRECTOTCORR (mm/dia)
    private final double radiacion;      // ALLSKY_SFC_SW_DWN (MJ/m2/dia)
    private final double humedad;        // RH2M (%)

    public RegistroClima(String municipio, String region, String cultivo,
                         double latitud, double longitud, LocalDate fecha,
                         double tempMax, double tempMin, double precipitacion,
                         double radiacion, double humedad) {
        this.municipio = municipio;
        this.region = region;
        this.cultivo = cultivo;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fecha = fecha;
        this.tempMax = tempMax;
        this.tempMin = tempMin;
        this.precipitacion = precipitacion;
        this.radiacion = radiacion;
        this.humedad = humedad;
    }

    public boolean esDiaSeco() {
        return precipitacion < UMBRAL_DIA_SECO_MM;
    }

    public String getMunicipio() { return municipio; }
    public String getRegion() { return region; }
    public String getCultivo() { return cultivo; }
    public double getLatitud() { return latitud; }
    public double getLongitud() { return longitud; }
    public LocalDate getFecha() { return fecha; }
    public double getTempMax() { return tempMax; }
    public double getTempMin() { return tempMin; }
    public double getPrecipitacion() { return precipitacion; }
    public double getRadiacion() { return radiacion; }
    public double getHumedad() { return humedad; }

    public static String encabezado() {
        return String.format("%-26s %-10s %7s %7s %8s %9s %7s",
                "Municipio", "Fecha", "TMax C", "TMin C", "Lluvia", "Radiacion", "Hum %");
    }

    public String comoFila() {
        return String.format("%-26s %-10s %7.1f %7.1f %8.1f %9.1f %7.0f",
                municipio, fecha, tempMax, tempMin, precipitacion, radiacion, humedad);
    }

    @Override
    public String toString() {
        return comoFila();
    }
}
