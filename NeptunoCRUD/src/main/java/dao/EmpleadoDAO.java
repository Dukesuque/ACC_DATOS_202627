package dao;

import conexion.Conexion;
import modelo.Empleado;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmpleadoDAO {
    private static final EmpleadoDAO INSTANCE = new EmpleadoDAO();
    private EmpleadoDAO() {}

    public static EmpleadoDAO getInstance() { return INSTANCE; }

    // Convierte la fila actual de un ResultSet en un objeto del modelo.
    private Empleado mapear(ResultSet rs) throws SQLException {
        return new Empleado(
                rs.getObject("id", Integer.class),
                rs.getString("apellidos"),
                rs.getString("nombre"),
                rs.getString("cargo"),
                rs.getString("tratamiento"),
                rs.getObject("fecha_nacimiento", LocalDate.class),
                rs.getObject("fecha_contratacion", LocalDate.class),
                rs.getString("direccion"),
                rs.getString("ciudad"),
                rs.getString("region"),
                rs.getString("cp"),
                rs.getString("pais"),
                rs.getString("telefono_domicilio"),
                rs.getString("extension"),
                rs.getString("notas"),
                rs.getObject("jefe_id", Integer.class));
    }

    public int insertar(Empleado obj) throws SQLException {
        String sql = "INSERT INTO empleados (apellidos, nombre, cargo, tratamiento, fecha_nacimiento, fecha_contratacion, direccion, ciudad, region, cp, pais, telefono_domicilio, extension, notas, jefe_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, obj.getApellidos());
            ps.setString(2, obj.getNombre());
            ps.setString(3, obj.getCargo());
            ps.setString(4, obj.getTratamiento());
            ps.setObject(5, obj.getFechaNacimiento(), Types.DATE);
            ps.setObject(6, obj.getFechaContratacion(), Types.DATE);
            ps.setString(7, obj.getDireccion());
            ps.setString(8, obj.getCiudad());
            ps.setString(9, obj.getRegion());
            ps.setString(10, obj.getCp());
            ps.setString(11, obj.getPais());
            ps.setString(12, obj.getTelefonoDomicilio());
            ps.setString(13, obj.getExtension());
            ps.setString(14, obj.getNotas());
            ps.setObject(15, obj.getJefeId(), Types.INTEGER);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) throw new SQLException("No se obtuvo el identificador generado.");
                int id = claves.getInt(1);
                obj.setId(id);
                return id;
            }
        }
    }

    public boolean actualizar(Empleado obj) throws SQLException {
        String sql = "UPDATE empleados SET apellidos = ?, nombre = ?, cargo = ?, tratamiento = ?, fecha_nacimiento = ?, fecha_contratacion = ?, direccion = ?, ciudad = ?, region = ?, cp = ?, pais = ?, telefono_domicilio = ?, extension = ?, notas = ?, jefe_id = ? WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, obj.getApellidos());
            ps.setString(2, obj.getNombre());
            ps.setString(3, obj.getCargo());
            ps.setString(4, obj.getTratamiento());
            ps.setObject(5, obj.getFechaNacimiento(), Types.DATE);
            ps.setObject(6, obj.getFechaContratacion(), Types.DATE);
            ps.setString(7, obj.getDireccion());
            ps.setString(8, obj.getCiudad());
            ps.setString(9, obj.getRegion());
            ps.setString(10, obj.getCp());
            ps.setString(11, obj.getPais());
            ps.setString(12, obj.getTelefonoDomicilio());
            ps.setString(13, obj.getExtension());
            ps.setString(14, obj.getNotas());
            ps.setObject(15, obj.getJefeId(), Types.INTEGER);
            ps.setObject(16, obj.getId(), Types.INTEGER);
            return ps.executeUpdate() == 1;
        }
    }

    public Empleado buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, apellidos, nombre, cargo, tratamiento, fecha_nacimiento, fecha_contratacion, direccion, ciudad, region, cp, pais, telefono_domicilio, extension, notas, jefe_id FROM empleados WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Empleado> listar() throws SQLException {
        String sql = "SELECT id, apellidos, nombre, cargo, tratamiento, fecha_nacimiento, fecha_contratacion, direccion, ciudad, region, cp, pais, telefono_domicilio, extension, notas, jefe_id FROM empleados ORDER BY id";
        List<Empleado> lista = new ArrayList<>();
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM empleados WHERE id = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }
}
