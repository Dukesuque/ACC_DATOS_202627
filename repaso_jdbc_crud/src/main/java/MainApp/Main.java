package MainApp;

import java.sql.SQLException;

import DAO.CityDao;
import DAO.CityDaoImplement;
import DAO.CountryDao;
import DAO.CountryDaoImplement;

public class Main {

    public static void main(String[] args) {
        CityDao ciudadDao = CityDaoImplement.getInstance();
        CountryDao paisDao = CountryDaoImplement.getInstance();

        try {
            System.out.println("City ID 5: " + ciudadDao.getById(5));
            System.out.println("Total cities: " + ciudadDao.getAll().size());

            System.out.println("Country ESP: " + paisDao.getById("ESP"));
            System.out.println("Total countries: " + paisDao.getAll().size());
        } catch (SQLException e) {
            System.out.println("SQL error: " + e.getMessage());
        }
    }
}