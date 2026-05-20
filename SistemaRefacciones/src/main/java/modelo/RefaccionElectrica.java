package modelo;

public class RefaccionElectrica extends Refaccion implements IEquipoISO {
    private double voltaje;

    public RefaccionElectrica(String codigo, String nombre, double precio, double voltaje) {
        super(codigo, nombre, precio);
        this.voltaje = voltaje;
    }

    public double getVoltaje() { return voltaje; }

    @Override
    public String getTipo() { return "Electrica"; }

    @Override
    public void generarReporte() {
        System.out.println("[ISO] Reporte generado para RefaccionElectrica: " + nombre + " | Voltaje: " + voltaje + "V");
    }

    @Override
    public void calibrar() {
        System.out.println("[ISO] Calibración realizada para RefaccionElectrica: " + nombre);
    }
}
