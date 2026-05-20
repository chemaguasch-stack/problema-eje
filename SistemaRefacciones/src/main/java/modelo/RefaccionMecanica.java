package modelo;

public class RefaccionMecanica extends Refaccion {
    private String tipoAleacion;

    public RefaccionMecanica(String codigo, String nombre, double precio, String tipoAleacion) {
        super(codigo, nombre, precio);
        this.tipoAleacion = tipoAleacion;
    }

    public String getTipoAleacion() { return tipoAleacion; }

    @Override
    public String getTipo() { return "Mecanica"; }
}
