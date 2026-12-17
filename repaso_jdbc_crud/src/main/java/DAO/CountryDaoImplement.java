package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import CONEXION.DataBaseConnection;
import MODELS.Country;

public class CountryDaoImplement implements CountryDao {

    private static CountryDaoImplement instance;

    static {
        instance = new CountryDaoImplement();
    }

    private CountryDaoImplement() {
    }

    public static CountryDaoImplement getInstance() {
        return instance;
    }

    @Override
    public int add(Country country) throws SQLException {
        String sql = "INSERT INTO country (Code, Name, Continent, Region, SurfaceArea, IndepYear, Population, LifeExpectancy, GNP, GNPOld, LocalName, GovernmentForm, HeadOfState, Capital, Code2) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        int result;

        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement pstm = conn.prepareStatement(sql)) {

            pstm.setString(1, country.getCode());
            pstm.setString(2, country.getName());
            pstm.setString(3, country.getContinent());
            pstm.setString(4, country.getRegion());
            pstm.setDouble(5, country.getSurfaceArea());
            pstm.setObject(6, country.getIndepYear(), Types.SMALLINT);
            pstm.setInt(7, country.getPopulation());
            pstm.setObject(8, country.getLifeExpectancy(), Types.DECIMAL);
            pstm.setObject(9, country.getGnp(), Types.DECIMAL);
            pstm.setObject(10, country.getGnpOld(), Types.DECIMAL);
            pstm.setString(11, country.getLocalName());
            pstm.setString(12, country.getGovernmentForm());
            pstm.setString(13, country.getHeadOfState());
            pstm.setObject(14, country.getCapital(), Types.INTEGER);
            pstm.setString(15, country.getCode2());

            result = pstm.executeUpdate();
        }

        return result;
    }

    @Override
    public Country getById(String code) throws SQLException {
        Country result = null;
        String sql = "SELECT * FROM country WHERE Code = ?";

        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement pstm = conn.prepareStatement(sql)) {

            pstm.setString(1, code);

            try (ResultSet rs = pstm.executeQuery()) {
                if (rs.next()) {
                    result = leerPais(rs);
                }
            }
        }

        return result;
    }

    @Override
    public List<Country> getAll() throws SQLException {
        String sql = "SELECT * FROM country";
        List<Country> result = new ArrayList<>();

        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement pstm = conn.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            while (rs.next()) {
                result.add(leerPais(rs));
            }
        }

        return result;
    }

    @Override
    public int update(Country country) throws SQLException {
        String sql = "UPDATE country SET Name = ?, Continent = ?, Region = ?, SurfaceArea = ?, IndepYear = ?, Population = ?, LifeExpectancy = ?, GNP = ?, GNPOld = ?, LocalName = ?, GovernmentForm = ?, HeadOfState = ?, Capital = ?, Code2 = ? WHERE Code = ?";
        int result;

        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement pstm = conn.prepareStatement(sql)) {

            pstm.setString(1, country.getName());
            pstm.setString(2, country.getContinent());
            pstm.setString(3, country.getRegion());
            pstm.setDouble(4, country.getSurfaceArea());
            pstm.setObject(5, country.getIndepYear(), Types.SMALLINT);
            pstm.setInt(6, country.getPopulation());
            pstm.setObject(7, country.getLifeExpectancy(), Types.DECIMAL);
            pstm.setObject(8, country.getGnp(), Types.DECIMAL);
            pstm.setObject(9, country.getGnpOld(), Types.DECIMAL);
            pstm.setString(10, country.getLocalName());
            pstm.setString(11, country.getGovernmentForm());
            pstm.setString(12, country.getHeadOfState());
            pstm.setObject(13, country.getCapital(), Types.INTEGER);
            pstm.setString(14, country.getCode2());
            pstm.setString(15, country.getCode());

            result = pstm.executeUpdate();
        }

        return result;
    }

    @Override
    public void delete(String code) throws SQLException {
        String sql = "DELETE FROM country WHERE Code = ?";

        try (Connection conn = DataBaseConnection.connect();
             PreparedStatement pstm = conn.prepareStatement(sql)) {

            pstm.setString(1, code);
            pstm.executeUpdate();
        }
    }

    private Country leerPais(ResultSet rs) throws SQLException {
        Country country = new Country();

        country.setCode(rs.getString("Code"));
        country.setName(rs.getString("Name"));
        country.setContinent(rs.getString("Continent"));
        country.setRegion(rs.getString("Region"));
        country.setSurfaceArea(rs.getDouble("SurfaceArea"));
        country.setIndepYear(rs.getObject("IndepYear", Integer.class));
        country.setPopulation(rs.getInt("Population"));
        country.setLifeExpectancy(rs.getObject("LifeExpectancy", Double.class));
        country.setGnp(rs.getObject("GNP", Double.class));
        country.setGnpOld(rs.getObject("GNPOld", Double.class));
        country.setLocalName(rs.getString("LocalName"));
        country.setGovernmentForm(rs.getString("GovernmentForm"));
        country.setHeadOfState(rs.getString("HeadOfState"));
        country.setCapital(rs.getObject("Capital", Integer.class));
        country.setCode2(rs.getString("Code2"));

        return country;
    }
}