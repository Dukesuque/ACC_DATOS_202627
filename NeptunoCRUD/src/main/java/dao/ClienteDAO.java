package dao;

import conexion.Conexion;
import modelo.Cliente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {
    private static final ClienteDAO INSTANCE = new ClienteDAO();
    private ClienteDAO() {}

    public static ClienteDAO getInstance() { return INSTANCE; }

    // Convierte la fila actual de un ResultSet en un objeto del modelo.
    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getObject("id", Integer.class),
                rs.getString("codigo"),
                rs.getString("empresa"),
                rs.getString("contacto"),
                rs.getString("cargo_contacto"),
                rs.getString("direccion"),
                rs.getString("ciudad"),
                rs.getString("region"),
                rs.getString("cp"),
                rs.getString("pais"),
                rs.getString("telefono"),
                rs.getString("fax"));
    }

    public int insertar(Cliente obj) throws SQLException {
        String sql = "INSERT INTO clientes (codigo, empresa, contacto, cargo_contacto, direccion, ciudad, region, cp, pais, telefono, fax) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, obj.getCodigo());
            ps.setString(2, obj.getEmpresa());
            ps.setString(3, obj.getContacto());
            ps.setString(4, obj.getCargoContacto());
            ps.setString(5, obj.getDireccion());
            ps.setString(6, obj.getCiudad());
            ps.setString(7, obj.getRegion());
            ps.setString(8, obj.getCp());
            ps.setString(9, obj.getPais());
            ps.setString(10, obj.getTelefono());
            ps.setString(11, obj.getFax());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) throw new SQLException("No se obtuvo el identificador generado.");
                int id = claves.getInt(1);
                obj.setId(id);
                return id;
            }
        }
    }

    public boolean actualizar(Cliente obj) throws SQLException {
        String sql = "UPDATE clientes SET codigo = ?, empresa = ?, contacto = ?, cargo_contacto = ?, direccion = ?, ciudad = ?, region = ?, cp = ?, pais = ?, telefono = ?, fax = ? WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, obj.getCodigo());
            ps.setString(2, obj.getEmpresa());
            ps.setString(3, obj.getContacto());
            ps.setString(4, obj.getCargoContacto());
            ps.setString(5, obj.getDireccion());
            ps.setString(6, obj.getCiudad());
            ps.setString(7, obj.getRegion());
            ps.setString(8, obj.getCp());
            ps.setString(9, obj.getPais());
            ps.setString(10, obj.getTelefono());
            ps.setString(11, obj.getFax());
            ps.setObject(12, obj.getId(), Types.INTEGER);
            return ps.executeUpdate() == 1;
        }
    }

    public Cliente buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, codigo, empresa, contacto, cargo_contacto, direccion, ciudad, region, cp, pais, telefono, fax FROM clientes WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Cliente> listar() throws SQLException {
        String sql = "SELECT id, codigo, empresa, contacto, cargo_contacto, direccion, ciudad, region, cp, pais, telefono, fax FROM clientes ORDER BY id";
        List<Cliente> lista = new ArrayList<>();
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }
}
