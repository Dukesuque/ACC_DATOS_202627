package DAO;

import java.sql.SQLException;
import java.util.List;

import MODELS.Country;

public interface CountryDao {

    int add(Country country) throws SQLException;

    Country getById(String code) throws SQLException;

    List<Country> getAll() throws SQLException;

    int update(Country country) throws SQLException;

    void delete(String code) throws SQLException;
}