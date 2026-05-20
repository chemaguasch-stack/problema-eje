package modelo;

public class ServidorLocal implements IEquipoISO {
    private String idServidor;

    public ServidorLocal(String idServidor) {
        this.idServidor = idServidor;
    }

    public String getIdServidor() { return idServidor; }

    @Override
    public void generarReporte() {
        System.out.println("[ISO] Reporte generado para ServidorLocal: " + idServidor);
    }

    @Override
    public void calibrar() {
        System.out.println("[ISO] Calibración realizada para ServidorLocal: " + idServidor);
    }
}
