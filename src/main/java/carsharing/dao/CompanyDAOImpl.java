package carsharing.dao;

import carsharing.entity.Company;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static carsharing.DatabaseInfoDetails.DB_URL;
import static carsharing.DatabaseInfoDetails.JDBC_DRIVER;

/**
 * Implementation of the CompanyDAO interface using JDBC to interact with the H2 database.
 */
public class CompanyDAOImpl implements CompanyDAO {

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
//            Connection connection = DriverManager.getConnection(DB_URL, USER, PASS);
            Connection connection = DriverManager.getConnection(DB_URL);
            connection.setAutoCommit(true); // This requirement is dedicated for this task!
            return connection;
        } catch (ClassNotFoundException e) {
            throw new SQLException("JDBC Driver not found", e);
        }
    }

    @Override
    public Optional<Company> findById(int id) {
        String sql = "SELECT * FROM COMPANY WHERE ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Company company = new Company(
                    rs.getInt("ID"),
                    rs.getString("NAME")
                );
                return Optional.of(company);
            }

            return Optional.empty();
        } catch (SQLException e) {
            System.out.println("Error finding company by ID: " + e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public List<Company> findAll() {
        String sql = "SELECT * FROM COMPANY ORDER BY ID";
        List<Company> companies = new ArrayList<>();

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Company company = new Company(
                    rs.getInt("ID"),
                    rs.getString("NAME")
                );
                companies.add(company);
            }

            return companies;
        } catch (SQLException e) {
            System.out.println("Error finding all companies: " + e.getMessage());
            return companies;
        }
    }

    @Override
    public int save(String companyName) {
        String sql = "INSERT INTO COMPANY (NAME) VALUES (?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, companyName);
            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating company failed, no rows affected.");
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    System.out.println("The company was created!");
                    return id;
                } else {
                    throw new SQLException("Creating company failed, no ID obtained.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error saving company: " + e.getMessage());
            return -1;
        }
    }

    @Override
    public boolean update(Company company) {
        String sql = "UPDATE COMPANY SET NAME = ? WHERE ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, company.getName());
            stmt.setInt(2, company.getId());

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.out.println("Error updating company: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM COMPANY WHERE ID = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            System.out.println("Error deleting company: " + e.getMessage());
            return false;
        }
    }
}
