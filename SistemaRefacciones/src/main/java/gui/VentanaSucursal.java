package gui;

import dao.RefaccionDAO;
import modelo.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VentanaSucursal extends JFrame {
    private Sucursal sucursal;
    private RefaccionDAO refaccionDAO;
    private DefaultTableModel modeloTabla;

    private JTextField txtCodigo, txtNombre, txtPrecio, txtExtra;
    private JComboBox<String> cmbTipo;

    public VentanaSucursal(Sucursal sucursal) {
        this.sucursal = sucursal;
        this.refaccionDAO = new RefaccionDAO();

        setTitle("Sucursal: " + sucursal.getNombre());
        setSize(950, 550); // Ajuste de tamaño para el menú lateral
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // AGREGAMOS EL MENÚ LATERAL IZQUIERDO DE NAVEGACIÓN
        add(construirPanelLateral(), BorderLayout.WEST);

        add(construirTabla(), BorderLayout.CENTER);
        add(construirFormulario(), BorderLayout.SOUTH);
        add(construirPanelAuditoria(), BorderLayout.NORTH);

        cargarRefacciones();
    }

    private JPanel construirPanelLateral() {
        JPanel panelLateral = new JPanel();
        panelLateral.setLayout(new GridLayout(6, 1, 5, 10));
        panelLateral.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelLateral.setBackground(Color.WHITE);

        JLabel lblMenu = new JLabel("MENÚ", SwingConstants.CENTER);
        lblMenu.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        JButton btnInicio = new JButton("Dashboard");
        JButton btnInv = new JButton("📦 Inventario");
        JButton btnVentas = new JButton("🛒 Ventas");
        JButton btnProv = new JButton("🚚 Sucursal");

        btnProv.setEnabled(false); 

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

        // ACCIÓN: Ir a Ventas
        btnVentas.addActionListener(e -> {
            dispose();
            new VentanaVentas(sucursal).setVisible(true);
        });

        panelLateral.add(lblMenu);
        panelLateral.add(btnInicio);
        panelLateral.add(btnInv);
        panelLateral.add(btnVentas);
        panelLateral.add(btnProv);

        return panelLateral;
    }

    private JScrollPane construirTabla() {
        modeloTabla = new DefaultTableModel(new String[]{"Código", "Nombre", "Precio", "Tipo"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable tabla = new JTable(modeloTabla);
        return new JScrollPane(tabla);
    }

    private JPanel construirFormulario() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Nueva Refacción"));

        panel.add(new JLabel("Código:"));
        txtCodigo = new JTextField();
        panel.add(txtCodigo);

        panel.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        panel.add(txtNombre);

        panel.add(new JLabel("Precio:"));
        txtPrecio = new JTextField();
        panel.add(txtPrecio);

        panel.add(new JLabel("Tipo:"));
        cmbTipo = new JComboBox<>(new String[]{"Mecanica", "Electrica"});
        panel.add(cmbTipo);

        JLabel lblExtra = new JLabel("Especificación (Material):");
        panel.add(lblExtra);
        txtExtra = new JTextField();
        panel.add(txtExtra);

        cmbTipo.addActionListener(e -> {
            if ("Mecanica".equals(cmbTipo.getSelectedItem())) {
                lblExtra.setText("Especificación (Material):");
            } else {
                lblExtra.setText("Voltaje:");
            }
        });

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(e -> guardarRefaccion());
        panel.add(btnGuardar);

        return panel;
    }

    private JPanel construirPanelAuditoria() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.add(new JLabel("Usuario: Administrador"));
        return panel;
    }

    private void cargarRefacciones() {
        modeloTabla.setRowCount(0);
        List<Refaccion> lista = refaccionDAO.obtenerPorSucursal(sucursal.getIdSucursal());
        for (Refaccion r : lista) {
            modeloTabla.addRow(new Object[]{r.getCodigo(), r.getNombre(), r.getPrecio(), r.getTipo()});
        }
    }

    private void guardarRefaccion() {
        try {
            String codigo = txtCodigo.getText().trim();
            String nombre = txtNombre.getText().trim();
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            String tipo = (String) cmbTipo.getSelectedItem();
            String extra = txtExtra.getText().trim();

            if (codigo.isEmpty() || nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Código y nombre son obligatorios.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Refaccion nueva;
            if ("Mecanica".equals(tipo)) {
                nueva = new RefaccionMecanica(codigo, nombre, precio, extra);
            } else {
                double voltaje = extra.isEmpty() ? 0 : Double.parseDouble(extra);
                nueva = new RefaccionElectrica(codigo, nombre, precio, voltaje);
            }

            if (refaccionDAO.guardar(nueva, sucursal.getIdSucursal())) {
                sucursal.agregarRefaccion(nueva);
                modeloTabla.addRow(new Object[]{nueva.getCodigo(), nueva.getNombre(), nueva.getPrecio(), nueva.getTipo()});
                txtCodigo.setText(""); txtNombre.setText(""); txtPrecio.setText(""); txtExtra.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Precio o voltaje inválido.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de validación", JOptionPane.ERROR_MESSAGE);
        }
    }
}