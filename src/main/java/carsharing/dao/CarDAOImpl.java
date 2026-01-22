package carsharing.dao;

import carsharing.DatabaseInfoDetails;
import carsharing.entity.Car;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static carsharing.DatabaseInfoDetails.DB_URL;

/**
 * Implementation of the CarDAO interface using JDBC to interact with the H2 database.
 */
public class CarDAOImpl implements CarDAO {

    // Database credentials
    private static final String USER = "sa";
    private static final String PASS = "";

    /**
     * Get a connection to the database
     *
     * @return a Connection object
     * @throws SQLException if a database access error occurs
     */
    private Connection getConnection() throws SQLException {
        try {
            // Register JDBC driver
            Class.forName(DatabaseInfoDetails.JDBC_DRIVER);
            // Open a connection
            Connection connection = DriverManager.getConnection(DB_URL);
            connection.setAutoCommit(true); // This requirement is dedicated for this task!
            return connection;
        } catch (ClassNotFoundException e) {
            throw new SQLException("JDBC Driver not found", e);
        }
    }

    @Override
    public Optional<Car> findById(int id) {
        String sql = "SELECT * FROM CAR WHERE ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Car car = new Car(
                    rs.getInt("ID"),
                    rs.getString("NAME"),
                    rs.getInt("COMPANY_ID")
                );
                return Optional.of(car);
            }

            return Optional.empty();
        } catch (SQLException e) {
            System.out.println("Error finding car by ID: " + e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public List<Car> findAll() {
        String sql = "SELECT * FROM CAR ORDER BY ID";
        List<Car> cars = new ArrayList<>();

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Car car = new Car(
                    rs.getInt("ID"),
                    rs.getString("NAME"),
                    rs.getInt("COMPANY_ID")
                );
                cars.add(car);
            }

            return cars;
        } catch (SQLException e) {
            System.out.println("Error finding all cars: " + e.getMessage());
            return cars;
        }
    }

    @Override
    public List<Car> findByCompanyId(int companyId) {
        String sql = "SELECT * FROM CAR WHERE COMPANY_ID = ? ORDER BY ID";
        List<Car> cars = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, companyId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Car car = new Car(
                    rs.getInt("ID"),
                    rs.getString("NAME"),
                    rs.getInt("COMPANY_ID")
                );
                cars.add(car);
            }

            return cars;
        } catch (SQLException e) {
            System.out.println("Error finding cars by company ID: " + e.getMessage());
            return cars;
        }
    }

    @Override
    public int save(String name, int companyId) {
        String sql = "INSERT INTO CAR (NAME, COMPANY_ID) VALUES (?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, name);
            stmt.setInt(2, companyId);
            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating car failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    System.out.println("The car was created!");
                    return id;
                } else {
                    throw new SQLException("Creating car failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error saving car: " + e.getMessage());
            return -1;
        }
    }

    @Override
    public boolean update(Car car) {
        String sql = "UPDATE CAR SET NAME = ?, COMPANY_ID = ? WHERE ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, car.getName());
            stmt.setInt(2, car.getCompanyId());
            stmt.setInt(3, car.getId());

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.out.println("Error updating car: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM CAR WHERE ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting car: " + e.getMessage());
            return false;
        }
    }
}
