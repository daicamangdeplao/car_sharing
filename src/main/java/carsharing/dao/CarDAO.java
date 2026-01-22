package carsharing.dao;

import carsharing.entity.Car;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Car entity.
 * Defines operations that can be performed on the Car table in the database.
 */
public interface CarDAO {

    /**
     * Find a car by its ID
     *
     * @param id the ID of the car to find
     * @return an Optional containing the car if found, or empty if not found
     */
    Optional<Car> findById(int id);

    /**
     * Find all cars in the database
     *
     * @return a list of all cars, sorted by ID
     */
    List<Car> findAll();

    /**
     * Find all cars belonging to a specific company
     *
     * @param companyId the ID of the company
     * @return a list of cars belonging to the company, sorted by ID
     */
    List<Car> findByCompanyId(int companyId);

    /**
     * Save a new car to the database
     *
     * @param name the name of the car to save
     * @param companyId the ID of the company that owns the car
     * @return the ID of the newly created car
     */
    int save(String name, int companyId);

    /**
     * Update an existing car in the database
     *
     * @param car the car to update
     * @return true if the update was successful, false otherwise
     */
    boolean update(Car car);

    /**
     * Delete a car from the database
     *
     * @param id the ID of the car to delete
     * @return true if the deletion was successful, false otherwise
     */
    boolean delete(int id);
}
