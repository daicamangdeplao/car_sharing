package carsharing.dao;

import carsharing.entity.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static carsharing.DatabaseInfoDetails.DB_URL;
import static carsharing.DatabaseInfoDetails.JDBC_DRIVER;

/**
 * Implementation of the CustomerDAL interface using JDBC to interact with the H2 database.
 */
public class CustomerDAOImpl implements CustomerDAO {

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
            Class.forName(JDBC_DRIVER);
            // Open a connection
            Connection connection = DriverManager.getConnection(DB_URL);
            connection.setAutoCommit(true); // This requirement is dedicated for this task!
            return connection;
        } catch (ClassNotFoundException e) {
            throw new SQLException("JDBC Driver not found", e);
        }
    }

    @Override
    public Optional<Customer> findById(int id) {
        String sql = "SELECT * FROM CUSTOMER WHERE ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Customer customer = new Customer(
                    rs.getInt("ID"),
                    rs.getString("NAME"),
                    rs.getInt("RENTED_CAR_ID")
                );
                return Optional.of(customer);
            }

            return Optional.empty();
        } catch (SQLException e) {
            System.out.println("Error finding customer by ID: " + e.getMessage());
            return Optional.empty();
        }
    }

//    @Override
//    public Optional<Customer> findByRentedCarId(int rentedCarId) {
//        String sql = "SELECT * FROM CUSTOMER WHERE RENTED_CAR_ID = ?";
//        try (Connection conn = getConnection()) {
//            PreparedStatement stmt = conn.prepareStatement(sql);
//            stmt.setInt(1, rentedCarId);
//            ResultSet rs = stmt.executeQuery();
//
//            if (rs.next()) {
//                Customer customer = new Customer(
//                    rs.getInt("ID"),
//                    rs.getString("NAME"),
//                    rs.getInt("RENTED_CAR_ID")
//                );
//                return Optional.of(customer);
//            }
//
//        } catch (SQLException e) {
//            System.out.println("Error finding customer by rented car ID: " + e.getMessage());
//            return Optional.empty();
//        }
//
//        return Optional.empty();
//    }
//
    @Override
    public List<Customer> findAll() {
        String sql = "SELECT * FROM CUSTOMER ORDER BY ID";
        List<Customer> customers = new ArrayList<>();

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Customer customer = new Customer(
                    rs.getInt("ID"),
                    rs.getString("NAME"),
                    rs.getInt("RENTED_CAR_ID")
                );
                customers.add(customer);
            }

            return customers;
        } catch (SQLException e) {
            System.out.println("Error finding all customers: " + e.getMessage());
            return customers;
        }
    }

    @Override
    public int save(String name) {
        String sql = "INSERT INTO CUSTOMER (NAME) VALUES (?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, name);
            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating customer failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    System.out.println("The customer was added!");
                    return id;
                } else {
                    throw new SQLException("Creating customer failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error saving customer: " + e.getMessage());
            return -1;
        }
    }

    @Override
    public boolean update(Customer customer) {
        String sql = "UPDATE CUSTOMER SET NAME = ?, RENTED_CAR_ID = ? WHERE ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, customer.getName());
//            stmt.setInt(2, customer.getRentedCarId());
            if (customer.getRentedCarId() == 0) {
                stmt.setNull(2, Types.INTEGER);
            } else {
                stmt.setInt(2, customer.getRentedCarId());
            }
            stmt.setInt(3, customer.getId());

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.out.println("Error updating customer: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM CUSTOMER WHERE ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting customer: " + e.getMessage());
            return false;
        }
    }
}
