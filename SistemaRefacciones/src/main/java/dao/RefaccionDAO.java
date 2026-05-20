package dao;

import db.Conexion;
import modelo.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RefaccionDAO {

    public List<Refaccion> obtenerPorSucursal(String idSucursal) {
        List<Refaccion> lista = new ArrayList<>();
        String sql = "SELECT codigo, nombre, precio, tipo_refaccion FROM refacciones WHERE id_sucursal = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, idSucursal);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String tipo = rs.getString("tipo_refaccion");
                Refaccion r;
                if ("Mecanica".equals(tipo)) {
                    r = new RefaccionMecanica(rs.getString("codigo"), rs.getString("nombre"), rs.getDouble("precio"), "N/A");
                } else {
                    r = new RefaccionElectrica(rs.getString("codigo"), rs.getString("nombre"), rs.getDouble("precio"), 0);
                }
                lista.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public boolean guardar(Refaccion r, String idSucursal) {
        String sql = "INSERT INTO refacciones (codigo, nombre, precio, tipo_refaccion, id_sucursal) VALUES (?,?,?,?,?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getCodigo());
            ps.setString(2, r.getNombre());
            ps.setDouble(3, r.getPrecio());
            ps.setString(4, r.getTipo());
            ps.setString(5, idSucursal);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
