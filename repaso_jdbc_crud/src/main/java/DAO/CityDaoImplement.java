package DAO;

import CONEXION.DataBaseConnection;
import MODELS.city;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CityDaoImplement implements CityDao {

    private static CityDaoImplement instance;

    static {
        instance = new CityDaoImplement();
    }

    private CityDaoImplement() {
    }

    public static CityDaoImplement getInstance() {
        return instance;
    }

    @Override
    public int add(city ciudad) throws SQLException {
    	String sql = "INSERT INTO city (Name, CountryCode, District, Population) VALUES (?, ?, ?, ?)";

        int result;

        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement pstm = conn.prepareStatement(sql)) {

            pstm.setString(1, ciudad.getName());
            pstm.setString(2, ciudad.getCountryCode());
            pstm.setString(3, ciudad.getDistrict());
            pstm.setInt(4, ciudad.getPopulation());

            result = pstm.executeUpdate();
        }

        return result;
    }

    @Override
    public city getById(int id) throws SQLException {
        city result = null;
        String sql = "SELECT * FROM city WHERE ID = ?";

        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement pstm = conn.prepareStatement(sql)) {

            pstm.setInt(1, id);

            try (ResultSet rs = pstm.executeQuery()) {
                while (rs.next()) {
                    result = new city();
                    result.setId(rs.getInt("ID"));
                    result.setName(rs.getString("Name"));
                    result.setCountryCode(rs.getString("CountryCode"));
                    result.setDistrict(rs.getString("District"));
                    result.setPopulation(rs.getInt("Population"));
                }
            }
        }

        return result;
    }

    @Override
    public List<city> getAll() throws SQLException {
        String sql = "SELECT * FROM city";
        List<city> result = new ArrayList<>();

        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement pstm = conn.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            city ciudad;

            while (rs.next()) {
                ciudad = new city();
                ciudad.setId(rs.getInt("ID"));
                ciudad.setName(rs.getString("Name"));
                ciudad.setCountryCode(rs.getString("CountryCode"));
                ciudad.setDistrict(rs.getString("District"));
                ciudad.setPopulation(rs.getInt("Population"));
                result.add(ciudad);
            }
        }

        return result;
    }

    @Override
    public int update(city ciudad) throws SQLException {
    	String sql = "UPDATE city SET Name = ?, CountryCode = ?, District = ?, Population = ? WHERE ID = ?";

        int result;

        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement pstm = conn.prepareStatement(sql)) {

            pstm.setString(1, ciudad.getName());
            pstm.setString(2, ciudad.getCountryCode());
            pstm.setString(3, ciudad.getDistrict());
            pstm.setInt(4, ciudad.getPopulation());
            pstm.setInt(5, ciudad.getId());

            result = pstm.executeUpdate();
        }

        return result;
    }

    @Override
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM city WHERE ID = ?";

        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement pstm = conn.prepareStatement(sql)) {

            pstm.setInt(1, id);
            pstm.executeUpdate();
        }
    }
}