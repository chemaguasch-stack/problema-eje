package gui; 

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import modelo.Sucursal; 

public class VentanaInventario extends JFrame {
    private JPanel panelLateral, panelSuperior, panelCentral, panelInferior;
    private JTextField txtBuscador;
    private JComboBox<String> comboCategoria;
    private JButton btnBuscar, btnNuevo, btnDetalle, btnSalir;
    private JTable tablaRefacciones;
    private DefaultTableModel modeloTabla;
    
    private modelo.Sucursal sucursal; 

    public VentanaInventario(modelo.Sucursal sucursal) {
        this.sucursal = sucursal; 
        
        setTitle("Refacciones Industriales - Inventario de: " + sucursal.getNombre());
        setSize(900, 600);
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
        
        JButton btnInicio = new JButton("Dashboard");
        JButton btnInv = new JButton("📦 Inventario"); 
        JButton btnVentas = new JButton("🛒 Ventas");
        JButton btnProv = new JButton("🚚 Sucursal");

        btnInv.setEnabled(false); 

        // ACCIÓN: Regresar al Dashboard Principal
        btnInicio.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose(); 
                VentanaPrincipal principal = new VentanaPrincipal();
                principal.setVisible(true);
            }
        });

        // ACCIÓN: Ir a Ventas
        btnVentas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                VentanaVentas ventasView = new VentanaVentas(sucursal);
                ventasView.setVisible(true);
            }
        });

        // ACCIÓN: Ir a Sucursal
        btnProv.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                VentanaSucursal sucursalView = new VentanaSucursal(sucursal);
                sucursalView.setVisible(true);
            }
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

        panelSuperior.add(new JLabel("Buscar Refacción:"));
        txtBuscador = new JTextField(20);
        panelSuperior.add(txtBuscador);

        panelSuperior.add(new JLabel("Categoría:"));
        String[] categorias = {"Todas", "Rodamientos", "Retenes", "Bandas", "Conexiones Hidráulicas"};
        comboCategoria = new JComboBox<>(categorias);
        panelSuperior.add(comboCategoria);

        btnBuscar = new JButton("Buscar");
        panelSuperior.add(btnBuscar);
        
        btnBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                buscarEnBaseDatos(); 
            }
        });

        add(panelSuperior, BorderLayout.NORTH);
    }

    private void crearPanelCentral() {
        panelCentral = new JPanel(new BorderLayout());
        panelCentral.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        String[] columnas = {"Código", "Nombre de la Refacción", "Precio", "Tipo"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        
        tablaRefacciones = new JTable(modeloTabla);
        JScrollPane scrollPane = new JScrollPane(tablaRefacciones);
        
        panelCentral.add(scrollPane, BorderLayout.CENTER);
        add(panelCentral, BorderLayout.CENTER);

        buscarEnBaseDatos();
    }

    private void buscarEnBaseDatos() {
        modeloTabla.setRowCount(0); 
        String sql = "SELECT codigo, nombre, precio, tipo_refaccion FROM refacciones WHERE id_sucursal = ?";
        
        String textoBuscado = txtBuscador.getText().trim();
        if (!textoBuscado.isEmpty()) {
            sql += " AND LOWER(nombre) LIKE LOWER(?)";
        }

        try (java.sql.Connection con = db.Conexion.getConexion();
             java.sql.PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, sucursal.getIdSucursal());
            
            if (!textoBuscado.isEmpty()) {
                ps.setString(2, "%" + textoBuscado + "%");
            }
            
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modeloTabla.addRow(new Object[]{
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getDouble("precio"),
                        rs.getString("tipo_refaccion")
                    });
                }
            }
            
        } catch (java.sql.SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Error al conectar a la base de datos de refacciones:\n" + ex.getMessage(), 
                "Error de Conexión", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void crearPanelInferior() {
        panelInferior = new JPanel();
        panelInferior.setLayout(new FlowLayout(FlowLayout.RIGHT, 15, 15));

        btnDetalle = new JButton("Ver Detalle / Editar");
        btnNuevo = new JButton("＋ Nueva Refacción");
        btnSalir = new JButton("Salir");

        panelInferior.add(btnDetalle);
        panelInferior.add(btnNuevo);
        panelInferior.add(btnSalir);

        add(panelInferior, BorderLayout.SOUTH);

        btnNuevo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(null, 
                    "Aquí se abrirá el formulario para ingresar refacciones en " + sucursal.getNombre(), 
                    "Aviso del Sistema", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        btnSalir.addActionListener(e -> dispose());
    }

    private void aplicarColores() {
        Color azulIndustrial = new Color(30, 58, 138);
        Color grisClaro = new Color(243, 244, 246);
        Color verdeExito = new Color(16, 185, 129);

        panelSuperior.setBackground(grisClaro);
        panelInferior.setBackground(grisClaro);
        panelLateral.setBackground(Color.WHITE);

        btnBuscar.setBackground(azulIndustrial);
        btnBuscar.setForeground(Color.WHITE);
        
        btnNuevo.setBackground(verdeExito);
        btnNuevo.setForeground(Color.WHITE);
        btnNuevo.setFont(new Font("Segoe UI", Font.BOLD, 12));

        btnDetalle.setBackground(Color.WHITE);
    }
}