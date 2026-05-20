package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import modelo.Sucursal;

public class VentanaVentas extends JFrame {

    private JPanel panelLateral, panelSuperior, panelCentral, panelInferior;
    private JTextField txtCodigoRefaccion, txtCantidad;
    private JButton btnAñadir, btnCobrar, btnInicio, btnInv, btnVentas, btnProv;
    private JTable tablaCarrito;
    private DefaultTableModel modeloCarrito;
    private JLabel lblTotal;
    
    private double totalVenta = 0.0;
    private Sucursal sucursal;

    public VentanaVentas(Sucursal sucursal) {
        this.sucursal = sucursal;

        setTitle("Punto de Venta - " + sucursal.getNombre());
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        crearPanelLateral();
        crearPanelSuperior();
        crearPanelCentral();
        crearPanelInferior();

        aplicarColores();
    }

    private void crearPanelLateral() {
        panelLateral = new JPanel();
        panelLateral.setLayout(new GridLayout(6, 1, 5, 10));
        panelLateral.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel lblMenu = new JLabel("MENÚ", SwingConstants.CENTER);
        lblMenu.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        btnInicio = new JButton("Dashboard");
        btnInv = new JButton("📦 Inventario");
        btnVentas = new JButton("🛒 Ventas");
        btnProv = new JButton("🚚 Sucursal");

        btnVentas.setEnabled(false); 

        // ACCIÓN: Regresar al Dashboard Principal
        btnInicio.addActionListener(e -> {
            dispose();
            new VentanaPrincipal().setVisible(true);
        });

        // ACCIÓN: Ir a Inventario
        btnInv.addActionListener(e -> {
            dispose();
            new VentanaInventario(sucursal).setVisible(true);
        });

        // ACCIÓN: Ir a Sucursal
        btnProv.addActionListener(e -> {
            dispose();
            new VentanaSucursal(sucursal).setVisible(true);
        });

        panelLateral.add(lblMenu);
        panelLateral.add(btnInicio);
        panelLateral.add(btnInv);
        panelLateral.add(btnVentas);
        panelLateral.add(btnProv);

        add(panelLateral, BorderLayout.WEST);
    }

    private void crearPanelSuperior() {
        panelSuperior = new JPanel();
        panelSuperior.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 15));

        panelSuperior.add(new JLabel("Código Refacción:"));
        txtCodigoRefaccion = new JTextField(12);
        panelSuperior.add(txtCodigoRefaccion);

        panelSuperior.add(new JLabel("Cantidad:"));
        txtCantidad = new JTextField(5);
        txtCantidad.setText("1");
        panelSuperior.add(txtCantidad);

        btnAñadir = new JButton("🛒 Añadir al Carrito");
        panelSuperior.add(btnAñadir);

        btnAñadir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                agregarArticuloDesdeBD();
            }
        });

        add(panelSuperior, BorderLayout.NORTH);
    }

    private void crearPanelCentral() {
        panelCentral = new JPanel(new BorderLayout());
        panelCentral.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        String[] columnas = {"Código", "Descripción", "Precio Unitario", "Cantidad", "Subtotal"};
        modeloCarrito = new DefaultTableModel(columnas, 0);
        
        tablaCarrito = new JTable(modeloCarrito);
        JScrollPane scrollPane = new JScrollPane(tablaCarrito);
        
        panelCentral.add(scrollPane, BorderLayout.CENTER);
        add(panelCentral, BorderLayout.CENTER);
    }

    private void crearPanelInferior() {
        panelInferior = new JPanel();
        panelInferior.setLayout(new BorderLayout(10, 10));
        panelInferior.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        lblTotal = new JLabel("TOTAL: $0.00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 24));
        panelInferior.add(lblTotal, BorderLayout.WEST);

        btnCobrar = new JButton("💳 Registrar y Procesar Venta");
        btnCobrar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panelInferior.add(btnCobrar, BorderLayout.EAST);

        btnCobrar.addActionListener(e -> {
            if (modeloCarrito.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "El carrito está vacío.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "¡Venta procesada con éxito por un total de: " + lblTotal.getText() + "!", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            modeloCarrito.setRowCount(0); 
            totalVenta = 0.0;
            lblTotal.setText("TOTAL: $0.00");
        });

        add(panelInferior, BorderLayout.SOUTH);
    }

    private void agregarArticuloDesdeBD() {
        String codigoIngresado = txtCodigoRefaccion.getText().trim();
        String cantidadStr = txtCantidad.getText().trim();

        if (codigoIngresado.isEmpty() || cantidadStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor llena el código y la cantidad.", "Campos Vacíos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(cantidadStr);
            if (cantidad <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Cantidad inválida.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String sql = "SELECT nombre, precio FROM refacciones WHERE codigo = ? AND id_sucursal = ?";

        try (java.sql.Connection con = db.Conexion.getConexion();
             java.sql.PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigoIngresado);
            ps.setString(2, sucursal.getIdSucursal());

            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String nombre = rs.getString("nombre");
                    double precio = rs.getDouble("precio");
                    double subtotal = precio * cantidad;

                    modeloCarrito.addRow(new Object[]{codigoIngresado, nombre, precio, cantidad, subtotal});

                    totalVenta += subtotal;
                    lblTotal.setText(String.format("TOTAL: $%.2f", totalVenta));

                    txtCodigoRefaccion.setText("");
                    txtCantidad.setText("1");
                    txtCodigoRefaccion.requestFocus();
                } else {
                    JOptionPane.showMessageDialog(this, "No se encontró ninguna refacción con ese código en esta sucursal.", "No Encontrado", JOptionPane.ERROR_MESSAGE);
                }
            }

        } catch (java.sql.SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error en la base de datos: " + ex.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aplicarColores() {
        Color azulIndustrial = new Color(30, 58, 138);
        Color grisClaro = new Color(243, 244, 246);
        Color verdeExito = new Color(16, 185, 129);

        panelSuperior.setBackground(grisClaro);
        panelInferior.setBackground(grisClaro);
        panelLateral.setBackground(Color.WHITE);

        btnAñadir.setBackground(azulIndustrial);
        btnAñadir.setForeground(Color.WHITE);
        btnCobrar.setBackground(verdeExito);
        btnCobrar.setForeground(Color.WHITE);
    }
}