package dao;

import conexion.Conexion;
import modelo.Proveedor;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProveedorDAO {
    private static final ProveedorDAO INSTANCE = new ProveedorDAO();
    private ProveedorDAO() {}

    public static ProveedorDAO getInstance() { return INSTANCE; }

    // Convierte la fila actual de un ResultSet en un objeto del modelo.
    private Proveedor mapear(ResultSet rs) throws SQLException {
        return new Proveedor(
                rs.getObject("id", Integer.class),
                rs.getString("empresa"),
                rs.getString("contacto"),
                rs.getString("cargo_contacto"),
                rs.getString("direccion"),
                rs.getString("ciudad"),
                rs.getString("region"),
                rs.getString("cp"),
                rs.getString("pais"),
                rs.getString("telefono"),
                rs.getString("fax"),
                rs.getString("web"));
    }

    public int insertar(Proveedor obj) throws SQLException {
        String sql = "INSERT INTO proveedores (empresa, contacto, cargo_contacto, direccion, ciudad, region, cp, pais, telefono, fax, web) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, obj.getEmpresa());
            ps.setString(2, obj.getContacto());
            ps.setString(3, obj.getCargoContacto());
            ps.setString(4, obj.getDireccion());
            ps.setString(5, obj.getCiudad());
            ps.setString(6, obj.getRegion());
            ps.setString(7, obj.getCp());
            ps.setString(8, obj.getPais());
            ps.setString(9, obj.getTelefono());
            ps.setString(10, obj.getFax());
            ps.setString(11, obj.getWeb());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) throw new SQLException("No se obtuvo el identificador generado.");
                int id = claves.getInt(1);
                obj.setId(id);
                return id;
            }
        }
    }

    public boolean actualizar(Proveedor obj) throws SQLException {
        String sql = "UPDATE proveedores SET empresa = ?, contacto = ?, cargo_contacto = ?, direccion = ?, ciudad = ?, region = ?, cp = ?, pais = ?, telefono = ?, fax = ?, web = ? WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, obj.getEmpresa());
            ps.setString(2, obj.getContacto());
            ps.setString(3, obj.getCargoContacto());
            ps.setString(4, obj.getDireccion());
            ps.setString(5, obj.getCiudad());
            ps.setString(6, obj.getRegion());
            ps.setString(7, obj.getCp());
            ps.setString(8, obj.getPais());
            ps.setString(9, obj.getTelefono());
            ps.setString(10, obj.getFax());
            ps.setString(11, obj.getWeb());
            ps.setObject(12, obj.getId(), Types.INTEGER);
            return ps.executeUpdate() == 1;
        }
    }

    public Proveedor buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, empresa, contacto, cargo_contacto, direccion, ciudad, region, cp, pais, telefono, fax, web FROM proveedores WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Proveedor> listar() throws SQLException {
        String sql = "SELECT id, empresa, contacto, cargo_contacto, direccion, ciudad, region, cp, pais, telefono, fax, web FROM proveedores ORDER BY id";
        List<Proveedor> lista = new ArrayList<>();
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM proveedores WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }
}
