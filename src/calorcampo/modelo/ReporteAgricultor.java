package calorcampo.modelo;

/** Reporte de dano que envia un agricultor (se procesa en la Cola, FIFO). */
public class ReporteAgricultor {

    private final int numero;
    private final String productor;
    private final String municipio;
    private final String cultivo;
    private final String danio;

    public ReporteAgricultor(int numero, String productor, String municipio,
                             String cultivo, String danio) {
        this.numero = numero;
        this.productor = productor;
        this.municipio = municipio;
        this.cultivo = cultivo;
        this.danio = danio;
    }

    public int getNumero() { return numero; }
    public String getProductor() { return productor; }
    public String getMunicipio() { return municipio; }
    public String getCultivo() { return cultivo; }
    public String getDanio() { return danio; }

    @Override
    public String toString() {
        return String.format("Reporte #%03d | %-20s | %-22s | %-5s | %s",
                numero, productor, municipio, cultivo, danio);
    }
}
