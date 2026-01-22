package carsharing.dao;

import carsharing.entity.Customer;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Customer entity.
 * Defines operations that can be performed on the Customer table in the database.
 */
public interface CustomerDAO {

    /**
     * Find a customer by its ID
     *
     * @param id the ID of the customer to find
     * @return an Optional containing the customer if found, or empty if not found
     */
    Optional<Customer> findById(int id);

//    Optional<Customer> findByRentedCarId(int rentedCarId);

    /**
     * Find all customers in the database
     *
     * @return a list of all customers, sorted by ID
     */
    List<Customer> findAll();

    /**
     * Save a new customer to the database
     *
     * @param name the name of the customer to save
     * @return the ID of the newly created customer
     */
    int save(String name);

    /**
     * Update an existing customer in the database
     *
     * @param customer the customer to update
     * @return true if the update was successful, false otherwise
     */
    boolean update(Customer customer);

    /**
     * Delete a customer from the database
     *
     * @param id the ID of the customer to delete
     * @return true if the deletion was successful, false otherwise
     */
    boolean delete(int id);
}
