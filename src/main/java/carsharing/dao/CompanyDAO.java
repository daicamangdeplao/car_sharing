package carsharing.dao;

import carsharing.entity.Company;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Company entity.
 * Defines operations that can be performed on the Company table in the database.
 */
public interface CompanyDAO {

    /**
     * Find a company by its ID
     *
     * @param id the ID of the company to find
     * @return an Optional containing the company if found, or empty if not found
     */
    Optional<Company> findById(int id);

    /**
     * Find all companies in the database
     *
     * @return a list of all companies, sorted by ID
     */
    List<Company> findAll();

    /**
     * Save a new company to the database
     *
     * @param companyName the name of the company to save
     * @return the ID of the newly created company
     */
    int save(String companyName);

    /**
     * Update an existing company in the database
     *
     * @param company the company to update
     * @return true if the update was successful, false otherwise
     */
    boolean update(Company company);

    /**
     * Delete a company from the database
     *
     * @param id the ID of the company to delete
     * @return true if the deletion was successful, false otherwise
     */
    boolean delete(int id);
}
