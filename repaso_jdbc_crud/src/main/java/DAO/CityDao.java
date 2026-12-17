package DAO;

import java.sql.SQLException;
import java.util.List;

import MODELS.city;
import CONEXION.DataBaseConnection;

public interface CityDao {

    city getById(int id) throws SQLException;

    List<city> getAll() throws SQLException;

    int add(city ciudad) throws SQLException;

    int update(city ciudad) throws SQLException;

    void delete(int id) throws SQLException;
}