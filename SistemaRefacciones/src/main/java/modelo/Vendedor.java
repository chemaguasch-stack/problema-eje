package modelo;

public class Vendedor {
    private String nombre;
    private String numEmpleado;

    public Vendedor(String nombre, String numEmpleado) {
        this.nombre = nombre;
        this.numEmpleado = numEmpleado;
    }

    public String getNombre() { return nombre; }
    public String getNumEmpleado() { return numEmpleado; }
}
