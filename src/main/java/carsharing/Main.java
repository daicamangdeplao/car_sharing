package carsharing;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Main {

    //  Database credentials (no need to use credentials if you use the default user)
    static final String USER = "sa";
    static final String PASS = "";

    public static void main(String[] args) throws SQLException {
        createTableIfNotExists(args);
        LoginPage loginPage = new LoginPage();
        loginPage.printMainMenu();
    }


    public static void createTableIfNotExists(String[] args) throws SQLException {
        String databaseFileName = DatabaseInfoDetails.DATABASE_FILENAME;
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("-databaseFileName")) {
                databaseFileName = args[i + 1];
            }
        }

        Connection conn = null;
        Statement stmt = null;
        try {
            // STEP 1: Register JDBC driver
            Class.forName(DatabaseInfoDetails.JDBC_DRIVER);

            //STEP 2: Open a connection
            System.out.println("Connecting to database...");
            conn = DriverManager.getConnection(DatabaseInfoDetails.DB_URL);
            conn.setAutoCommit(true);

            //STEP 3: Execute a query
            System.out.println("Creating table in given database...");
            stmt = conn.createStatement();
            //            String sql = "CREATE TABLE   COMPANY " +
//                    "(ID INTEGER not NULL, " +
//                    " NAME VARCHAR(255), " +
//                    " PRIMARY KEY ( id ))";

            String createCompanyTableSQL = """
                    CREATE TABLE IF NOT EXISTS COMPANY 
                    (ID INTEGER NOT NULL AUTO_INCREMENT, 
                    NAME VARCHAR(255) UNIQUE NOT NULL, 
                    PRIMARY KEY (ID))
                    """;
            stmt.executeUpdate(createCompanyTableSQL);
            System.out.println("Created COMPANY table in given database...");

            String createCarTableSQL = """
                    CREATE TABLE IF NOT EXISTS CAR 
                    (ID INTEGER NOT NULL AUTO_INCREMENT, 
                    NAME VARCHAR(255) UNIQUE NOT NULL, 
                    COMPANY_ID INTEGER NOT NULL,
                    PRIMARY KEY (ID),
                    FOREIGN KEY (COMPANY_ID) REFERENCES COMPANY(ID))
                    """;
            stmt.executeUpdate(createCarTableSQL);
            System.out.println("Created CAR table in given database...");

            String createCustomerTableSQL = """
                    CREATE TABLE IF NOT EXISTS CUSTOMER 
                    (ID INTEGER NOT NULL AUTO_INCREMENT, 
                    NAME VARCHAR(255) UNIQUE NOT NULL, 
                    RENTED_CAR_ID INTEGER,
                    PRIMARY KEY (ID),
                    FOREIGN KEY (RENTED_CAR_ID) REFERENCES CAR(ID))
                    """;
            stmt.executeUpdate(createCustomerTableSQL);
            System.out.println("Created CUSTOMER table in given database...");

            // STEP 4: Clean-up environment
            stmt.close();
            conn.close();
        } catch (SQLException se) {
            //Handle errors for JDBC
            se.printStackTrace();
        } catch (Exception e) {
            //Handle errors for Class.forName
            e.printStackTrace();
        } finally {
            //finally block used to close resources
            try {
                if (stmt != null) stmt.close();
            } catch (SQLException se2) {
            } // nothing we can do
            try {
                if (conn != null) conn.close();
            } catch (SQLException se) {
                se.printStackTrace();
            } //end finally try
        } //end try
        System.out.println("Goodbye!");
    }
}
