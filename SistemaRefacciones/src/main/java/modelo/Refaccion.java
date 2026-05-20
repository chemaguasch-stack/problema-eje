package modelo;

public abstract class Refaccion {
    protected String codigo;
    protected String nombre;
    private double precio;

    public Refaccion(String codigo, String nombre, double precio) {
        this.codigo = codigo;
        this.nombre = nombre;
        setPrecio(precio);
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }

    public double getPrecio() { return precio; }

    public void setPrecio(double precio) {
        if (precio < 0) throw new IllegalArgumentException("El precio no puede ser negativo.");
        this.precio = precio;
    }

    public abstract String getTipo();
}
