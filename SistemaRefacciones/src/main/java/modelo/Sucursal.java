package modelo;

import java.util.ArrayList;
import java.util.List;
import modelo.Refaccion;
import modelo.Vendedor;
import modelo.ServidorLocal;
import modelo.IEquipoISO;

public class Sucursal {
    private String idSucursal;
    private String nombre;
    private String direccion;
    private final ServidorLocal servidor; 
    private List<Refaccion> inventario;
    private List<Vendedor> vendedores;

    public Sucursal(String idSucursal, String nombre, String direccion) {
        this.idSucursal = idSucursal;
        this.nombre = nombre;
        this.direccion = direccion;
        this.servidor = new ServidorLocal("SRV-" + idSucursal);
        this.inventario = new ArrayList<>();
        this.vendedores = new ArrayList<>();
    }

    public void agregarRefaccion(Refaccion r) { 
        inventario.add(r); 
    }
    
    public void agregarVendedor(Vendedor v) { 
        vendedores.add(v); 
    }

    public void realizarAuditoriaTecnica() {
        System.out.println("=== Auditoría Técnica: " + nombre + " ===");
        servidor.generarReporte();
        servidor.calibrar();
        for (Refaccion r : inventario) {
            if (r instanceof IEquipoISO) {
                IEquipoISO equipo = (IEquipoISO) r;
                equipo.generarReporte();
                equipo.calibrar();
            }
        }
    }

    public String getIdSucursal() { return idSucursal; }
    public String getNombre() { return nombre; }
    public String getDireccion() { return direccion; }
    public List<Refaccion> getInventario() { return inventario; }
    public ServidorLocal getServidor() { return servidor; }

    @Override
    public String toString() {
        return this.nombre; 
    }
}