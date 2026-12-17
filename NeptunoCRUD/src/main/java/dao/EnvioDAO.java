package dao;

import conexion.Conexion;
import modelo.Envio;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EnvioDAO {
    private static final EnvioDAO INSTANCE = new EnvioDAO();
    private EnvioDAO() {}

    public static EnvioDAO getInstance() { return INSTANCE; }

    // Convierte la fila actual de un ResultSet en un objeto del modelo.
    private Envio mapear(ResultSet rs) throws SQLException {
        return new Envio(
                rs.getObject("id", Integer.class),
                rs.getString("empresa"),
                rs.getString("telefono"));
    }

    public int insertar(Envio obj) throws SQLException {
        String sql = "INSERT INTO envios (empresa, telefono) VALUES (?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, obj.getEmpresa());
            ps.setString(2, obj.getTelefono());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) throw new SQLException("No se obtuvo el identificador generado.");
                int id = claves.getInt(1);
                obj.setId(id);
                return id;
            }
        }
    }

    public boolean actualizar(Envio obj) throws SQLException {
        String sql = "UPDATE envios SET empresa = ?, telefono = ? WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, obj.getEmpresa());
            ps.setString(2, obj.getTelefono());
            ps.setObject(3, obj.getId(), Types.INTEGER);
            return ps.executeUpdate() == 1;
        }
    }

    public Envio buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, empresa, telefono FROM envios WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Envio> listar() throws SQLException {
        String sql = "SELECT id, empresa, telefono FROM envios ORDER BY id";
        List<Envio> lista = new ArrayList<>();
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM envios WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }
}
