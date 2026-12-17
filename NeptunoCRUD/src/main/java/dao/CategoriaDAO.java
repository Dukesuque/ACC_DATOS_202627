package dao;

import conexion.Conexion;
import modelo.Categoria;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {
    private static final CategoriaDAO INSTANCE = new CategoriaDAO();
    private CategoriaDAO() {}

    public static CategoriaDAO getInstance() { return INSTANCE; }

    // Convierte la fila actual de un ResultSet en un objeto del modelo.
    private Categoria mapear(ResultSet rs) throws SQLException {
        return new Categoria(
                rs.getObject("id", Integer.class),
                rs.getString("categoria"),
                rs.getString("descripcion"));
    }

    public int insertar(Categoria obj) throws SQLException {
        String sql = "INSERT INTO categorias (categoria, descripcion) VALUES (?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, obj.getCategoria());
            ps.setString(2, obj.getDescripcion());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) throw new SQLException("No se obtuvo el identificador generado.");
                int id = claves.getInt(1);
                obj.setId(id);
                return id;
            }
        }
    }

    public boolean actualizar(Categoria obj) throws SQLException {
        String sql = "UPDATE categorias SET categoria = ?, descripcion = ? WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, obj.getCategoria());
            ps.setString(2, obj.getDescripcion());
            ps.setObject(3, obj.getId(), Types.INTEGER);
            return ps.executeUpdate() == 1;
        }
    }

    public Categoria buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, categoria, descripcion FROM categorias WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Categoria> listar() throws SQLException {
        String sql = "SELECT id, categoria, descripcion FROM categorias ORDER BY id";
        List<Categoria> lista = new ArrayList<>();
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM categorias WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }
}
