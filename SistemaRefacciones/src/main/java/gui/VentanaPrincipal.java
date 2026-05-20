package gui;

import dao.SucursalDAO;
import modelo.Sucursal;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class VentanaPrincipal extends JFrame {
    private SucursalDAO sucursalDAO;
    private DefaultListModel<Sucursal> modeloLista;

    public VentanaPrincipal() {
        sucursalDAO = new SucursalDAO();

        setTitle("Sistema de Refacciones Industriales");
        setSize(400, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        modeloLista = new DefaultListModel<>();
        JList<Sucursal> listaSucursales = new JList<>(modeloLista);
        listaSucursales.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(listaSucursales), BorderLayout.CENTER);

        JButton btnAbrir = new JButton("Abrir Sucursal");
        btnAbrir.addActionListener(e -> {
            Sucursal seleccionada = listaSucursales.getSelectedValue();
            if (seleccionada != null) {
                // 1. Cerramos el selector de sucursales
                dispose(); 
                
                // 2. Abrimos tu nueva VentanaInventario pasándole la sucursal seleccionada
                new VentanaInventario(seleccionada).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Selecciona una sucursal primero.");
            }
        });

        JPanel panelSur = new JPanel();
        panelSur.add(btnAbrir);
        add(panelSur, BorderLayout.SOUTH);
        add(new JLabel("  Sucursales registradas:", SwingConstants.LEFT), BorderLayout.NORTH);

        cargarSucursales();
    }

   private void cargarSucursales() {
    // 1. Limpiamos el modelo visual por si acaso para evitar residuos
    modeloLista.clear(); 
    
    // 2. Traemos la lista desde la base de datos
    List<Sucursal> lista = sucursalDAO.obtenerTodas();
    
    // 3. Validamos que no venga nula o vacía
    if (lista != null && !lista.isEmpty()) {
        for (Sucursal s : lista) {
            // Agregamos el nombre o una combinación limpia que Swing pueda renderizar como texto
            modeloLista.addElement(s); 
        }
    } else {
        System.out.println("Ojo: La lista devuelta por el DAO está vacía o es nula.");
    }
}
   

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}
