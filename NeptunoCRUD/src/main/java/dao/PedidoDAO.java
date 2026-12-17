package dao;

import conexion.Conexion;
import modelo.Pedido;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {
    private static final PedidoDAO INSTANCE = new PedidoDAO();
    private PedidoDAO() {}

    public static PedidoDAO getInstance() { return INSTANCE; }

    // Convierte la fila actual de un ResultSet en un objeto del modelo.
    private Pedido mapear(ResultSet rs) throws SQLException {
        return new Pedido(
                rs.getObject("id", Integer.class),
                rs.getObject("cliente_id", Integer.class),
                rs.getObject("empleado_id", Integer.class),
                rs.getObject("fecha_pedido", LocalDate.class),
                rs.getObject("fecha_entrega", LocalDate.class),
                rs.getObject("fecha_envio", LocalDate.class),
                rs.getObject("envio_id", Integer.class),
                rs.getBigDecimal("cargo"),
                rs.getString("destinatario"),
                rs.getString("direccion_destinatario"),
                rs.getString("ciudad_destinatario"),
                rs.getString("region_destinatario"),
                rs.getString("cp_destinatario"),
                rs.getString("pais_destinatario"));
    }

    public int insertar(Pedido obj) throws SQLException {
        String sql = "INSERT INTO pedidos (cliente_id, empleado_id, fecha_pedido, fecha_entrega, fecha_envio, envio_id, cargo, destinatario, direccion_destinatario, ciudad_destinatario, region_destinatario, cp_destinatario, pais_destinatario) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, obj.getClienteId(), Types.INTEGER);
            ps.setObject(2, obj.getEmpleadoId(), Types.INTEGER);
            ps.setObject(3, obj.getFechaPedido(), Types.DATE);
            ps.setObject(4, obj.getFechaEntrega(), Types.DATE);
            ps.setObject(5, obj.getFechaEnvio(), Types.DATE);
            ps.setObject(6, obj.getEnvioId(), Types.INTEGER);
            ps.setBigDecimal(7, obj.getCargo());
            ps.setString(8, obj.getDestinatario());
            ps.setString(9, obj.getDireccionDestinatario());
            ps.setString(10, obj.getCiudadDestinatario());
            ps.setString(11, obj.getRegionDestinatario());
            ps.setString(12, obj.getCpDestinatario());
            ps.setString(13, obj.getPaisDestinatario());
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) throw new SQLException("No se obtuvo el identificador generado.");
                int id = claves.getInt(1);
                obj.setId(id);
                return id;
            }
        }
    }

    public boolean actualizar(Pedido obj) throws SQLException {
        String sql = "UPDATE pedidos SET cliente_id = ?, empleado_id = ?, fecha_pedido = ?, fecha_entrega = ?, fecha_envio = ?, envio_id = ?, cargo = ?, destinatario = ?, direccion_destinatario = ?, ciudad_destinatario = ?, region_destinatario = ?, cp_destinatario = ?, pais_destinatario = ? WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, obj.getClienteId(), Types.INTEGER);
            ps.setObject(2, obj.getEmpleadoId(), Types.INTEGER);
            ps.setObject(3, obj.getFechaPedido(), Types.DATE);
            ps.setObject(4, obj.getFechaEntrega(), Types.DATE);
            ps.setObject(5, obj.getFechaEnvio(), Types.DATE);
            ps.setObject(6, obj.getEnvioId(), Types.INTEGER);
            ps.setBigDecimal(7, obj.getCargo());
            ps.setString(8, obj.getDestinatario());
            ps.setString(9, obj.getDireccionDestinatario());
            ps.setString(10, obj.getCiudadDestinatario());
            ps.setString(11, obj.getRegionDestinatario());
            ps.setString(12, obj.getCpDestinatario());
            ps.setString(13, obj.getPaisDestinatario());
            ps.setObject(14, obj.getId(), Types.INTEGER);
            return ps.executeUpdate() == 1;
        }
    }

    public Pedido buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, cliente_id, empleado_id, fecha_pedido, fecha_entrega, fecha_envio, envio_id, cargo, destinatario, direccion_destinatario, ciudad_destinatario, region_destinatario, cp_destinatario, pais_destinatario FROM pedidos WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Pedido> listar() throws SQLException {
        String sql = "SELECT id, cliente_id, empleado_id, fecha_pedido, fecha_entrega, fecha_envio, envio_id, cargo, destinatario, direccion_destinatario, ciudad_destinatario, region_destinatario, cp_destinatario, pais_destinatario FROM pedidos ORDER BY id";
        List<Pedido> lista = new ArrayList<>();
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM pedidos WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }
}
