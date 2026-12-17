package dao;

import conexion.Conexion;
import modelo.Detalle;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DetalleDAO {
    private static final DetalleDAO INSTANCE = new DetalleDAO();
    private DetalleDAO() {}

    public static DetalleDAO getInstance() { return INSTANCE; }

    // Convierte la fila actual de un ResultSet en un objeto del modelo.
    private Detalle mapear(ResultSet rs) throws SQLException {
        return new Detalle(
                rs.getObject("pedido_id", Integer.class),
                rs.getObject("producto_id", Integer.class),
                rs.getBigDecimal("precio_unidad"),
                rs.getObject("cantidad", Integer.class),
                rs.getObject("descuento", Double.class));
    }

    public boolean insertar(Detalle obj) throws SQLException {
        String sql = "INSERT INTO detalles (pedido_id, producto_id, precio_unidad, cantidad, descuento) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getPedidoId(), Types.INTEGER);
            ps.setObject(2, obj.getProductoId(), Types.INTEGER);
            ps.setBigDecimal(3, obj.getPrecioUnidad());
            ps.setObject(4, obj.getCantidad(), Types.SMALLINT);
            ps.setObject(5, obj.getDescuento(), Types.DOUBLE);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean actualizar(Detalle obj) throws SQLException {
        String sql = "UPDATE detalles SET precio_unidad = ?, cantidad = ?, descuento = ? WHERE pedido_id = ? AND producto_id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, obj.getPrecioUnidad());
            ps.setObject(2, obj.getCantidad(), Types.SMALLINT);
            ps.setObject(3, obj.getDescuento(), Types.DOUBLE);
            ps.setObject(4, obj.getPedidoId(), Types.INTEGER);
            ps.setObject(5, obj.getProductoId(), Types.INTEGER);
            return ps.executeUpdate() == 1;
        }
    }

    public Detalle buscarPorId(int pedidoId, int productoId) throws SQLException {
        String sql = "SELECT pedido_id, producto_id, precio_unidad, cantidad, descuento FROM detalles WHERE pedido_id = ? AND producto_id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, pedidoId);
            ps.setInt(2, productoId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Detalle> listar() throws SQLException {
        String sql = "SELECT pedido_id, producto_id, precio_unidad, cantidad, descuento FROM detalles ORDER BY pedido_id, producto_id";
        List<Detalle> lista = new ArrayList<>();
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public boolean eliminar(int pedidoId, int productoId) throws SQLException {
        String sql = "DELETE FROM detalles WHERE pedido_id = ? AND producto_id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, pedidoId);
            ps.setInt(2, productoId);
            return ps.executeUpdate() == 1;
        }
    }
}
